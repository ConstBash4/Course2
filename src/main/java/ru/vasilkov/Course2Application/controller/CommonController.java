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
        log.debug("Переадресация корня / → /index");
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String home() {
        log.debug("Показ главной страницы /index");
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        log.debug("Показ страницы «Информация» /about");
        return "about";
    }

//    @GetMapping("/login")
//    public String login() {
//        log.debug("Показ страницы входа /login");
//        return "login";
//    }
//
//    @GetMapping("/register")
//    public String showRegistrationForm(Model model) {
//        log.debug("Отображение формы регистрации /register");
//        UserDto user = new UserDto();
//        model.addAttribute("user", user);
//        return "register";
//    }
//
//    @PostMapping("/register/save")
//    public String registration(@Valid @ModelAttribute("user") UserDto userDto,
//                               BindingResult result,
//                               Model model) {
//        log.info("Начат процесс регистрации пользователя «{}»", userDto.getUsername());
//        Optional<UserDto> existingUser = userService.findByUsername(userDto.getUsername());
//
//        if(existingUser.isPresent()) {
//            log.warn("Пользователь «{}» пытается зарегистрироваться повторно", userDto.getUsername());
//            result.rejectValue("username", null,
//                    "Пользователь с таким именем уже существует.");
//        }
//
//        if(result.hasErrors()) {
//            log.warn("Регистрация завершилась ошибками валидации: {}", result.getAllErrors());
//            model.addAttribute("user", userDto);
//            return "/register";
//        }
//
//        userService.register(userDto);
//        log.info("Пользователь «{}» успешно зарегистрирован", userDto.getUsername());
//
//        return "redirect:/register?success";
//    }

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
        log.info("Начат процесс регистрации пользователя «{}»", userDto.getUsername());
        Optional<UserDto> existingUser = userService.findByUsername(userDto.getUsername());

        if(existingUser.isPresent()) {
            log.warn("Пользователь «{}» пытается зарегистрироваться повторно", userDto.getUsername());
            bindingResult.rejectValue("username", null,
                    "Пользователь с таким именем уже существует.");
        }

        if(bindingResult.hasErrors()) {
            log.warn("Регистрация завершилась ошибками валидации: {}", bindingResult.getAllErrors());
            return "auth-form";
        }

        userService.register(userDto);
        log.info("Пользователь «{}» успешно зарегистрирован", userDto.getUsername());
        redirectAttributes.addAttribute("success", true);
        return "redirect:/auth?mode=login";
    }
}
