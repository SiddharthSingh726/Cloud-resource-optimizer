package com.optimizer.controller;

import com.optimizer.model.CloudAccount;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.repository.CloudAccountRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/accounts")
public class AccountController {

    private final CloudAccountRepository accountRepository;

    public AccountController(CloudAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("accounts", accountRepository.findAll());
        model.addAttribute("newAccount", new CloudAccount());
        return "accounts";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute CloudAccount account, RedirectAttributes attrs) {
        account.setCreatedAt(LocalDateTime.now());
        account.setActive(true);
        accountRepository.save(account);
        attrs.addFlashAttribute("message", "Cloud account added successfully.");
        return "redirect:/accounts";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes attrs) {
        accountRepository.deleteById(id);
        attrs.addFlashAttribute("message", "Cloud account removed.");
        return "redirect:/accounts";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes attrs) {
        accountRepository.findById(id).ifPresent(acc -> {
            acc.setActive(!acc.getActive());
            accountRepository.save(acc);
        });
        attrs.addFlashAttribute("message", "Account status updated.");
        return "redirect:/accounts";
    }
}
