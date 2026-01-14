package ru.vasilkov.Course2Application.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import ru.vasilkov.Course2Application.dto.TripDto;
import ru.vasilkov.Course2Application.dto.UserDto;
import ru.vasilkov.Course2Application.dto.VehicleDto;
import ru.vasilkov.Course2Application.service.TripService;
import ru.vasilkov.Course2Application.service.UserService;
import ru.vasilkov.Course2Application.service.VehicleService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("/logistic")
public class LogisticController {

    private final TripService tripService;
    private final VehicleService vehicleService;
    private final UserService userService;

    public LogisticController(TripService tripService,
                              VehicleService vehicleService,
                              UserService userService) {
        this.tripService = tripService;
        this.vehicleService = vehicleService;
        this.userService = userService;
    }

    @GetMapping
    public ModelAndView listLogistic(Authentication authentication) {
        ModelAndView mav = new ModelAndView("list-logistic");

        String username = authentication.getName();
        Optional<UserDto> user = userService.findByUsername(username);
        log.debug("GET /logistic – начат вывод списка транспорта и поездок");
        log.debug("Пользователь, открывший страницу: {}", username);

        UserDto userDto = user
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        Long userId = userDto.getId();
        boolean isAdminOrReadOnly = userDto.getRoles().stream()
                .anyMatch(role -> hasAnyRole(role, "ADMIN", "READ_ONLY"));
        log.debug("Пользователь {} имеет роль ADMIN/READ_ONLY: {}", username, isAdminOrReadOnly);

        List<VehicleDto> vehicles;
        List<TripDto> trips;
        if (isAdminOrReadOnly) {
            vehicles = vehicleService.getAllVehicles();
            trips = tripService.getAllTrips();
        } else {                                 // роль USER (или любая другая)
            vehicles = vehicleService.getVehiclesByUserId(userId);
            trips = vehicles.stream()
                    .map(VehicleDto::getId)
                    .map(tripService::findByVehicleId)
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        }
        log.debug("Список содержит {} транспорта и {} рейсов", vehicles.size(), trips.size());

        mav.addObject("vehicles", vehicles);
        mav.addObject("trips", trips);
        return mav;
    }

    @GetMapping("/vehicleForm")
    public ModelAndView showVehicleForm(@RequestParam(required = false) Long vehicleId,
                                        Authentication authentication) {
        ModelAndView mav = new ModelAndView("vehicle-form");
        VehicleDto vehicleDto = (vehicleId != null)
                ? vehicleService.findById(vehicleId).orElse(new VehicleDto())
                : new VehicleDto();

        if(vehicleId == null) {vehicleDto.setOwnerId(getUserId(authentication));} // установка OwnerId при создании
        mav.addObject("vehicle", vehicleDto);
        //mav.addObject("current_user", userId);
        return mav;
    }

    @GetMapping("/tripForm")
    public ModelAndView showTripForm(@RequestParam Long vehicleId,
                                     @RequestParam(required = false) Long tripId) {
        ModelAndView mav = new ModelAndView("trip-form");
        TripDto tripDto = (tripId != null)
                ? tripService.findById(tripId).orElse(new TripDto())
                : new TripDto();

        tripDto.setVehicleId(vehicleId);
        mav.addObject("trip", tripDto);
        return mav;
    }

    @PostMapping("/createVehicle")
    public String createVehicle(@ModelAttribute VehicleDto vehicle) {
        log.debug("POST /logistic/createVehicle – создаётся транспорт: {}", vehicle);
        vehicleService.createVehicle(vehicle);
        return "redirect:/logistic";
    }

    @PostMapping("/createTrip")
    public String createTrip(@ModelAttribute TripDto trip) {
        log.debug("POST /logistic/createTrip – создаётся рейс: {}", trip);
        tripService.createTrip(trip);
        return "redirect:/logistic";
    }

    @PostMapping("/updateVehicle")
    public String updateVehicle(@ModelAttribute VehicleDto vehicle) {
        log.debug("POST /logistic/updateVehicle – обновляем транспорт id={}", vehicle.getId());
        vehicleService.updateVehicle(vehicle.getId(), vehicle);
        return "redirect:/logistic";
    }

    @PostMapping("/updateTrip")
    public String updateTrip(@ModelAttribute TripDto trip) {
        log.debug("POST /logistic/updateTrip – обновляем рейс id={}", trip.getId());
        tripService.updateTrip(trip.getId(), trip);
        return "redirect:/logistic";
    }

    @GetMapping("/deleteVehicle")
    public String deleteVehicle(@RequestParam Long vehicleId) {
        log.debug("GET /logistic/deleteVehicle – удаляем транспорт id={}", vehicleId);
        vehicleService.deleteVehicle(vehicleId);
        return "redirect:/logistic";
    }

    @GetMapping("/deleteTrip")
    public String deleteTrip(@RequestParam Long tripId) {
        log.debug("GET /logistic/deleteTrip – удаляем рейс id={}", tripId);
        tripService.deleteTrip(tripId);
        return "redirect:/logistic";
    }

    @GetMapping("/calc")
    public ModelAndView showCalcForm(@RequestParam(name = "year", required = false) Integer year, Authentication authentication) {
        log.debug("GET /logistic/calc – выводим форму расчёта эффективности");
        ModelAndView mav = new ModelAndView("calc-logistic");

        boolean is_admin = isAdmin(authentication);

        List<Integer> years = is_admin ? tripService.getTripYears() : tripService.getTripYearsById(getUserId(authentication));
        mav.addObject("years", years);
        log.debug("Доступные года с минимум двумя поездками: {}", years);

        if (year != null) {
            log.debug("Запрошен год: {}", year);

            BigDecimal efficiency;
            if (is_admin) {          // ADMIN
                efficiency = tripService.calculateFuelEfficiency(year);
            } else {                                // USER
                Long userId = getUserId(authentication); // <-- теперь через userService
                efficiency = tripService.calculateFuelEfficiencyForUser(year, userId);
            }

            mav.addObject("selected_year", year);
            mav.addObject("efficiency", efficiency);
            log.info("Калькуляция эффективности для года {} → {}", year, efficiency);
        }
        return mav;
    }

    @PostMapping("/calc")
    public String calc(@RequestParam("year") Integer year) {
        log.debug("POST /logistic/calc – перенаправляем к GET с параметром year={}", year);
        return "redirect:/logistic/calc?year=" + year;
    }

    private boolean hasAnyRole(String role, String... requiredRoles) {
        return Arrays.stream(requiredRoles)
                .anyMatch(req -> req.equalsIgnoreCase(role));
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private Long getUserId(Authentication authentication) {
        String username = authentication.getName();               // из Auth
        Optional<UserDto> opt = userService.findByUsername(username);

        return opt.map(UserDto::getId)     // UserDto должно иметь getId()
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Пользователь с username = " + username + " не найден"));
    }
}
