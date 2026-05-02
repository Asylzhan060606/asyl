package com.example.labka.controller;

import com.example.labka.dto.ProfileUpdateForm;
import com.example.labka.dto.PasswordChangeForm;
import com.example.labka.exception.BadRequestException;
import com.example.labka.model.Hotel;
import com.example.labka.model.User;
import com.example.labka.repository.HotelRepository;
import com.example.labka.service.HotelShowcaseContentService;
import com.example.labka.service.UserService;
import com.example.labka.service.AvatarStorageService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class HomeController {
    private final HotelRepository hotelRepository;
    private final HotelShowcaseContentService hotelShowcaseContentService;
    private final UserService userService;
    private final AvatarStorageService avatarStorageService;

    public HomeController(HotelRepository hotelRepository,
                          HotelShowcaseContentService hotelShowcaseContentService,
                          UserService userService,
                          AvatarStorageService avatarStorageService) {
        this.hotelRepository = hotelRepository;
        this.hotelShowcaseContentService = hotelShowcaseContentService;
        this.userService = userService;
        this.avatarStorageService = avatarStorageService;
    }

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("hotels", hotelRepository.findAll());
        return "home";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName()).orElseThrow();
        prepareProfileModel(authentication, model, user);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication,
                                @Valid @ModelAttribute("profileForm") ProfileUpdateForm form,
                                BindingResult bindingResult,
                                @RequestParam(name = "avatarFile", required = false) MultipartFile avatarFile,
                                Model model) {
        User existingUser = userService.findByUsername(authentication.getName()).orElseThrow();
        prepareProfileModel(authentication, model, existingUser);
        if (bindingResult.hasErrors()) {
            return "profile";
        }
        try {
            String avatarUrl = avatarStorageService.storeAvatar(authentication.getName(), avatarFile, existingUser.getAvatarUrl());
            userService.updateProfile(authentication.getName(), form, avatarUrl);
        } catch (BadRequestException ex) {
            bindingResult.reject("profileUpdate", ex.getMessage());
            return "profile";
        }
        return "redirect:/profile?updated";
    }

    @PostMapping("/profile/password/request")
    public String requestPasswordChange(Authentication authentication,
                                        @ModelAttribute("passwordChangeForm") PasswordChangeForm form,
                                        Model model) {
        User existingUser = userService.findByUsername(authentication.getName()).orElseThrow();
        prepareProfileModel(authentication, model, existingUser, form);
        try {
            userService.requestPasswordChange(authentication.getName(), form.getOldPassword(), form.getNewPassword(), form.getConfirmPassword());
            model.addAttribute("passwordCodeSent", true);
            return "profile";
        } catch (BadRequestException ex) {
            model.addAttribute("passwordError", ex.getMessage());
            return "profile";
        }
    }

    @PostMapping("/profile/password/confirm")
    public String confirmPasswordChange(Authentication authentication,
                                        @ModelAttribute("passwordChangeForm") PasswordChangeForm form,
                                        Model model) {
        User existingUser = userService.findByUsername(authentication.getName()).orElseThrow();
        prepareProfileModel(authentication, model, existingUser, form);
        try {
            userService.confirmPasswordChange(authentication.getName(), form.getCode());
            return "redirect:/profile?passwordChanged";
        } catch (BadRequestException ex) {
            model.addAttribute("passwordError", ex.getMessage());
            return "profile";
        }
    }

    @GetMapping("/hotels/{id}")
    public String hotelDetails(@PathVariable Long id, Authentication authentication, Model model) {
        Hotel hotel = hotelRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Hotel not found"));
        model.addAttribute("username", authentication.getName());
        model.addAttribute("hotel", hotel);
        model.addAttribute("content", hotelShowcaseContentService.getFor(hotel.getName(), hotel.getImageUrl()));
        return "hotel-details";
    }

    private void prepareProfileModel(Authentication authentication, Model model, User user) {
        prepareProfileModel(authentication, model, user, new PasswordChangeForm());
    }

    private void prepareProfileModel(Authentication authentication, Model model, User user, PasswordChangeForm passwordChangeForm) {
        model.addAttribute("username", authentication.getName());
        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setFullName(user.getFullName());
        model.addAttribute("profileForm", form);
        model.addAttribute("profileUser", user);
        model.addAttribute("passwordChangeForm", passwordChangeForm);
    }
}
