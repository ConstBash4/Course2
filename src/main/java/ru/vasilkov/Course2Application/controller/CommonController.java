package ru.vasilkov.Course2Application.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.vasilkov.Course2Application.dto.UserDto;
import ru.vasilkov.Course2Application.service.UserService;

import java.util.Optional;

@Slf4j
@Controller
public class CommonController {

    private UserService userService;

    public CommonController(UserService userService) {this.userService = userService;}

    @GetMapping("/")
    public String slash() {
        log.debug("redirect / → /index");
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String home() {
        log.debug("show /index");
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        log.debug("show /about");
        return "about";
    }

    @GetMapping("/auth")
    public ModelAndView auth(@RequestParam(value = "mode", defaultValue = "login") String mode) {
        ModelAndView mav = new ModelAndView("auth-form");

        //if ("register".equals(mode)) {
            // Для регистрации
            mav.addObject("user", new UserDto());
        //}
        mav.addObject("mode", mode);
        return mav;
    }

    @PostMapping("/register/save")
    public String registration(@Valid @ModelAttribute("user") UserDto userDto,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        log.info("user registration process started «{}»", userDto.getUsername());
        Optional<UserDto> existingUser = userService.findByUsername(userDto.getUsername());

        if(existingUser.isPresent()) {
            log.warn("User «{}» tries to register again", userDto.getUsername());
            bindingResult.rejectValue("username", null,
                    "Пользователь с таким именем уже существует");
        }

        if(bindingResult.hasErrors()) {
            log.warn("Registration failed with validation errors: {}", bindingResult.getAllErrors());
            return "auth-form";
        }

        userService.register(userDto);
        log.info("User «{}» successfully registered", userDto.getUsername());
        redirectAttributes.addAttribute("success", true);
        return "redirect:/auth?mode=login";
    }
}
