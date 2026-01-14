package ru.vasilkov.Course2Application.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import ru.vasilkov.Course2Application.dto.UserDto;
import ru.vasilkov.Course2Application.service.UserService;

import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/admin/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {this.userService = userService;}

    @GetMapping
    public ModelAndView listUsers(Authentication authentication) {
        ModelAndView mav = new ModelAndView("list-users");

        String username = authentication.getName();
        Optional<UserDto> user = userService.findByUsername(username);
        UserDto userDto = user
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        Long userId = userDto.getId();

        mav.addObject("users", userService.getAllUsers());
        mav.addObject("current_user", userId);
        return mav;
    }

//    @GetMapping("/userForm")
//    public ModelAndView showForm(@RequestParam(required = false) Long userId) {
//        ModelAndView mav = new ModelAndView("user-form");
//        UserDto user = (userId != null)
//                ? userService.findById(userId).orElse(new UserDto())
//                : new UserDto();
//
//        mav.addObject("user", user);
//        mav.addObject("list_roles", userService.getAllRoles());
//        return mav;
//    }

    @GetMapping("/userForm")
    public String showForm(@RequestParam(required = false) Long userId, Model model) {
        UserDto user = (userId != null)
                ? userService.findById(userId).orElse(new UserDto())
                : new UserDto();

        model.addAttribute("user", user);
        model.addAttribute("list_roles", userService.getAllRoles());
        return "user-form";
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute("user") UserDto userDto,
                             BindingResult bindingResult,
                             Model model) {
        Optional<UserDto> existingUser = userService.findById(userDto.getId());

        if(existingUser.isEmpty()) {
            log.warn("Пользователь «{}» пытается зарегистрироваться повторно", userDto.getUsername());
            bindingResult.rejectValue("username", null,
                    "Пользователь с таким id не найден.");
        }

        if(bindingResult.hasErrors()) {
            log.warn("Регистрация завершилась ошибками валидации: {}", bindingResult.getAllErrors());
            model.addAttribute("list_roles", userService.getAllRoles());
            return "user-form";
        }

        userService.updateUser(userDto.getId(), userDto);
        return "redirect:/admin/users";
    }

    @PostMapping("/create")
    public String createUser(@ModelAttribute("user") UserDto userDto,
                             BindingResult bindingResult,
                             Model model) {
        Optional<UserDto> existingUser = userService.findByUsername(userDto.getUsername());

        if(existingUser.isPresent()) {
            log.warn("Пользователь «{}» пытается зарегистрироваться повторно", userDto.getUsername());
            bindingResult.rejectValue("username", null,
                    "Пользователь с таким именем уже существует.");

        }

        if(bindingResult.hasErrors()) {
            log.warn("Регистрация завершилась ошибками валидации: {}", bindingResult.getAllErrors());
            model.addAttribute("list_roles", userService.getAllRoles());
            return "user-form";
        }

        userService.create(userDto);
        return "redirect:/admin/users";
    }

    @GetMapping("/delete")
    public String deleteUser(@RequestParam Long userId) {
        userService.deleteUser(userId);
        return "redirect:/admin/users";
    }
}
