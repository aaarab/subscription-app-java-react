package com.carrefour.kata.web.rest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.carrefour.kata.repository.UserRepository;
import com.carrefour.kata.service.UserService;
import com.carrefour.kata.service.dto.UserDTO;
import com.carrefour.kata.web.rest.errors.EmailAlreadyUsedException;
import com.carrefour.kata.web.rest.errors.UsernameAlreadyUsedException;
import com.carrefour.kata.web.rest.vm.ManagedUserVM;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountResourceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private AccountResource accountResource;

    @Test
    void testRegisterValid() {
        ManagedUserVM userDTO = new ManagedUserVM();
        userDTO.setLogin("test");
        userDTO.setEmail("test@test.com");

        accountResource.register(userDTO);

        verify(userService).register(userDTO);
    }

    @Test
    void testRegisterUsernameAlreadyUsed() {
        ManagedUserVM userDTO = new ManagedUserVM();
        userDTO.setLogin("existing");
        userDTO.setEmail("test@test.com");

        doThrow(new UsernameAlreadyUsedException()).when(userService).register(userDTO);

        assertThatThrownBy(() -> accountResource.register(userDTO)).isInstanceOf(UsernameAlreadyUsedException.class);
    }

    @Test
    void testRegisterEmailAlreadyUsed() {
        ManagedUserVM userDTO = new ManagedUserVM();
        userDTO.setLogin("test");
        userDTO.setEmail("existing@test.com");

        doThrow(new EmailAlreadyUsedException()).when(userService).register(userDTO);

        assertThatThrownBy(() -> accountResource.register(userDTO)).isInstanceOf(EmailAlreadyUsedException.class);
    }
}
