package com.carrefour.kata.web.rest;

import com.carrefour.kata.service.UserService;
import com.carrefour.kata.service.dto.UserDTO;
import com.carrefour.kata.web.rest.vm.ManagedUserVM;
import jakarta.validation.Valid;
import java.security.Principal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AbstractAuthenticationToken;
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

    @GetMapping("/account")
    public UserDTO getAccount(Principal principal) {
        if (principal instanceof AbstractAuthenticationToken) {
            return userService.getUserFromAuthentication((AbstractAuthenticationToken) principal);
        } else {
            throw new AccountResourceException("User could not be found");
        }
    }

    private static class AccountResourceException extends RuntimeException {

        private AccountResourceException(String message) {
            super(message);
        }
    }
}
