package com.carrefour.kata.web.rest;

import com.carrefour.kata.service.UserService;
import com.carrefour.kata.web.rest.vm.ManagedUserVM;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccountResource {

    private final UserService userService;

    private static final Logger LOG = LoggerFactory.getLogger(AccountResource.class);

    AccountResource(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody ManagedUserVM managedUserVM) {
        LOG.debug("REST request to register user : {}", managedUserVM.getLogin());

        userService.register(managedUserVM);
    }
}
