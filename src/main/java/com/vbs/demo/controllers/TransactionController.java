package com.vbs.demo.controllers;

import com.vbs.demo.Dto.TransactionDto;
import com.vbs.demo.Dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double new_balance = user.getBalance() + obj.getAmount();
        user.setBalance(new_balance);

        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(new_balance);
        t.setDescription("$"+obj.getAmount()+" Deposited");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Deposited Successfully";
    }
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double new_balance = user.getBalance() - obj.getAmount();
        if(new_balance < 0)
        {
            return "Insufficient Funds";
        }
        user.setBalance(new_balance);

        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(new_balance);
        t.setDescription("$"+obj.getAmount()+" Withdrawn");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Withdrawn Successfully";
    }
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User Not Found."));
        User rec = userRepo.findByUsername(obj.getUsername());
        if(rec == null)
        {
            return "Receiver Not Found";
        }
        if(obj.getAmount() < 1)
        {
            return "Invalid Amount";
        }
        if(sender.getId() == rec.getId())
        {
            return "Self transfer is not allowed";
        }
        double samount = sender.getBalance() - obj.getAmount();
        if(samount < 0)
        {
            return "Insufficient Funds";
        }
        sender.setBalance(sender.getBalance() - obj.getAmount());
        rec.setBalance(rec.getBalance() + obj.getAmount());
        userRepo.save(sender);
        userRepo.save(rec);


        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();
        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sender.getBalance());
        t1.setDescription("$"+obj.getAmount()+" Send to "+rec.getUsername());
        t1.setUserId(sender.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rec.getBalance());
        t2.setDescription("$"+obj.getAmount()+" Received from "+sender.getUsername());
        t2.setUserId(rec.getId());

        transactionRepo.save(t1);
        transactionRepo.save(t2);
        return "Transaction completed successfully";
    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }
}
