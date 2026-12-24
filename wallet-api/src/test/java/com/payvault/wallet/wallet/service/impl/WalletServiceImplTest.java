package com.payvault.wallet.wallet.service.impl;

import com.payvault.wallet.auth.dto.CreateWalletRequest;
import com.payvault.wallet.auth.dto.WalletResponse;
import com.payvault.wallet.user.enums.UserStatus;
import com.payvault.wallet.user.entity.AppUser;
import com.payvault.wallet.user.repository.AppUserRepository;
import com.payvault.wallet.wallet.repository.WalletRepository;
import com.payvault.wallet.wallet.entity.Wallet;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import com.payvault.wallet.exception.ResourceNotFoundException;
import com.payvault.wallet.exception.AccountDisabledException;
import com.payvault.wallet.exception.WalletAlreadyExistsException;
import java.util.Optional;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("Wallet Service Unit Tests")
class WalletServiceImplTest {

    @Mock
    AppUserRepository userRepository;
    @Mock
    WalletRepository walletRepository;
    @InjectMocks
    WalletServiceImpl walletService;

    @Mock
    private AppUser owner;

    private final Long ownerId = 1L;

//----------------------------------------------------//
//----------------------------------------------------//
//    For Setting thing up before testing
//    @BeforeAll
//    @BeforeEach
//----------------------------------------------------//

    @BeforeAll
    public static void beforeallTest(){
        System.out.println("Before All");
//        Can be used for database connection and stuffs
//        Should be static as it is bound to class level
//        Will be executed only once
//        System.out.println("Executed Before All");
    }

    @BeforeEach
    void setUp() {
        //Executes before each method
        System.out.println("Before Each");
        owner.setId(ownerId);
        owner.setStatus(UserStatus.ACTIVE);
    }

//----------------------------------------------------//
//----------------------------------------------------//
//    For cleaning up
//    @AfterEach
//    @AfterAll
//----------------------------------------------------//

    @AfterEach
    public void cleanUp(){
        System.out.println("After Each");
    }

    @AfterAll
    static void destroy(){
        System.out.println("After All Executed!!");
    }
//----------------------------------------------------//


//    The Act phase -> executing the code under test to verify its functionality.
//    The Assert phase -> verifies the expected outcomes of the Act.

    @Test
    @DisplayName("Should create wallet successfully")
    void createWallet_ShouldReturnWallet_WhenRequestIsValid() {

    // Arrange
    CreateWalletRequest request =
            new CreateWalletRequest("INR");

    when(owner.getStatus())
            .thenReturn(UserStatus.ACTIVE);

    when(userRepository.findById(ownerId))
            .thenReturn(Optional.of(owner));

    when(walletRepository
            .existsByOwner_IdAndCurrency(ownerId, "INR"))
            .thenReturn(false);

    when(walletRepository.save(any(Wallet.class)))
            .thenAnswer(invocation ->
                    invocation.getArgument(0));

    // Act -> executing the code under test to verify its functionality.
    WalletResponse response =
            walletService.createWallet(ownerId, request);

    // Assert -> verifies the expected outcomes of the Act.
    assertNotNull(response);
    assertEquals("INR", response.currency());

    verify(userRepository, times(1))
            .findById(ownerId);

    verify(walletRepository, times(1))
            .existsByOwner_IdAndCurrency(ownerId, "INR");

    verify(walletRepository, times(1))
            .save(any(Wallet.class));
    }

    // ==========================================
    // TC02: User not found
    // ==========================================

    @Test
    @DisplayName("Should throw exception when user is not found")
    void createWallet_ShouldThrowException_WhenUserNotFound() {

        // Arrange
        CreateWalletRequest request =
                new CreateWalletRequest("INR");

//        when(owner.getStatus())
//                .thenReturn(UserStatus.ACTIVE);

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.empty());

        // Act and Assert
        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> walletService.createWallet(
                                ownerId, request)
                );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository, times(1))
                .findById(ownerId);

        verifyNoInteractions(walletRepository);
    }

    // ==========================================
    // TC03: User account disabled
    // ==========================================

    @Test
    @DisplayName("Should reject wallet creation for inactive user")
    void createWallet_ShouldThrowException_WhenAccountDisabled() {

        // Arrange
        CreateWalletRequest request =
                new CreateWalletRequest("INR");

        UserStatus inactiveStatus =
                Arrays.stream(UserStatus.values())
                        .filter(status -> status != UserStatus.ACTIVE)
                        .findFirst()
                        .orElseThrow();

        when(owner.getStatus())
                .thenReturn(inactiveStatus);

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(owner));

        // Act and Assert
        assertThrows(
                AccountDisabledException.class,
                () -> walletService.createWallet(ownerId, request)
        );

        verify(userRepository).findById(ownerId);

        verify(owner).getStatus();

        verifyNoInteractions(walletRepository);
    }

    // ==========================================
    // TC04: Duplicate wallet
    // ==========================================

    @Test
    @DisplayName("Should reject duplicate wallet creation")
    void createWallet_ShouldThrowException_WhenWalletAlreadyExists() {


        // Arrange
        CreateWalletRequest request =
                new CreateWalletRequest("INR");

        when(owner.getStatus())
                .thenReturn(UserStatus.ACTIVE);

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(owner));

        when(walletRepository
                .existsByOwner_IdAndCurrency(ownerId, "INR"))
                .thenReturn(true);

        // Act and Assert
        assertThrows(
                WalletAlreadyExistsException.class,
                () -> walletService.createWallet(
                        ownerId, request)
        );

        verify(userRepository, times(1))
                .findById(ownerId);

        verify(walletRepository, times(1))
                .existsByOwner_IdAndCurrency(ownerId, "INR");

        verify(walletRepository, never())
                .save(any(Wallet.class));
    }

    // ==========================================
    // TC05: Currency normalization
    // ==========================================

    @ParameterizedTest
    @ValueSource(strings = {
            "inr",
            "INR",
            "InR",
            " inr ",
            "  INR  "
    })
    @DisplayName("Should normalize currency before creating wallet")
    void createWallet_ShouldNormalizeCurrency(String inputCurrency) {

        // Arrange
        CreateWalletRequest request =
                new CreateWalletRequest(inputCurrency);

        when(owner.getStatus())
                .thenReturn(UserStatus.ACTIVE);

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(owner));

        when(walletRepository
                .existsByOwner_IdAndCurrency(ownerId, "INR"))
                .thenReturn(false);

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        // Act
        WalletResponse response =
                walletService.createWallet(ownerId, request);

        // Assert
        assertNotNull(response);
        assertEquals("INR", response.currency());

        verify(walletRepository, times(1))
                .existsByOwner_IdAndCurrency(ownerId, "INR");

        verify(walletRepository, times(1))
                .save(any(Wallet.class));
    }

    // ==========================================
    // TC06: Verify persisted wallet data
    // ==========================================

    @Test
    @DisplayName("Should save wallet with correct owner and currency")
    void createWallet_ShouldSaveWallet_WithCorrectDetails() {

        // Arrange
        CreateWalletRequest request =
                new CreateWalletRequest("INR");

        when(owner.getStatus())
                .thenReturn(UserStatus.ACTIVE);

        when(owner.getId())
                .thenReturn(ownerId);

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(owner));

        when(walletRepository
                .existsByOwner_IdAndCurrency(ownerId, "INR"))
                .thenReturn(false);

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ArgumentCaptor<Wallet> walletCaptor =
                ArgumentCaptor.forClass(Wallet.class);

        // Act
        WalletResponse response =
                walletService.createWallet(ownerId, request);

        // Assert
        verify(walletRepository, times(1))
                .save(walletCaptor.capture());

        Wallet savedWallet = walletCaptor.getValue();

        assertNotNull(response);
        assertNotNull(savedWallet);
        assertEquals("INR", savedWallet.getCurrency());
        assertEquals(ownerId, savedWallet.getOwner().getId());
        assertSame(owner, savedWallet.getOwner());
    }
}