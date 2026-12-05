package com.vbs.demo.controllers;

import com.vbs.demo.Dto.DisplayDto;
import com.vbs.demo.Dto.LoginDto;
import com.vbs.demo.Dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @Autowired
    HistoryRepo historyRepo;
    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Successfully Registered";
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByUsername(u.getUsername());
        if(user == null)
        {
            return "User not found.";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Incorrect Password";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Incorrect Password";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user = userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }
    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(user.getName().equalsIgnoreCase(obj.getValue())) return "Username cannot be same";
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("password"))
        {
            if(user.getPassword().equalsIgnoreCase(obj.getValue())) return "Password cannot be same";
            user.setPassword(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("email"))
        {
            if(user.getEmail().equalsIgnoreCase(obj.getValue())) return "Email cannot be same";
            User user2 = userRepo.findByEmail(obj.getValue());
            if(user2 != null) return "Email already exists";
            user.setEmail(obj.getValue());
        }
        else
        {
            return "Invalid field";
        }
        userRepo.save(user);
        return "Update completed successfully";
    }
    @PostMapping("/add/{adminId}")
    public String adduser(@RequestBody User user, @PathVariable int adminId)
    {
        History h1 = new History();
        h1.setDescription("Admin "+ adminId+" Created new user "+user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("$"+user.getBalance()+" Deposited");
        t.setUserId(user.getId());
        transactionRepo.save(t);

        return "user add successfully";
    }
    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase("desc"))
        {
            sort = Sort.by(sortBy).descending();
        }
        else
        {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }
    @GetMapping("/users/{keyword}")
    public List<User>search(@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId, @PathVariable int adminId)
    {
        User user = userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        if(user.getBalance() > 0)
        {
            return "Please empty account to delete";
        }
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" deleted user "+userId);
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User deleted successfully";
    }
    @GetMapping("/histories")
    public List<History> getHistory()
    {
        return historyRepo.findAll();
    }
}
