package com.mstiniofoodplant.mstone.security;

import com.mstiniofoodplant.mstone.controller.InventoryController;
import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemUpdateRequest;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.model.User_Roles;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.service.InventoryService;
import com.mstiniofoodplant.mstone.service.UserEmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryItemMasterlistAccessTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private UserEmployeeService userEmployeeService;
    @Mock
    private EmployeesRepository employeesRepository;
    @Mock
    private UsersRepository usersRepository;
    @Mock
    private User_RolesRepository userRolesRepository;
    @Mock
    private RolesRepository rolesRepository;
    @Mock
    private InventoryService inventoryService;

    private CurrentUserResolver currentUserResolver;
    private InventoryController inventoryController;

    @BeforeEach
    void setUp() {
        currentUserResolver = new CurrentUserResolver(
                jwtTokenProvider,
                userEmployeeService,
                employeesRepository,
                usersRepository,
                userRolesRepository,
                rolesRepository);
        inventoryController = new InventoryController(inventoryService, currentUserResolver);
    }

    private HttpServletRequest mockAuthenticatedRequestOnly() {
        UUID userId = UUID.randomUUID();
        String token = "token-" + userId;

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(token)).thenReturn(userId);
        return request;
    }

    private HttpServletRequest mockRequestWithRole(String roleName) {
        UUID userId = UUID.randomUUID();
        Long roleId = 1L;
        String token = "token-" + userId;

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(token)).thenReturn(userId);

        User_Roles userRole = new User_Roles();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);

        Roles role = new Roles();
        role.setId(roleId);
        role.setRoleName(roleName);

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(userRole));
        when(rolesRepository.findById(roleId)).thenReturn(Optional.of(role));
        return request;
    }

    @Test
    @DisplayName("Any authenticated role (Employee, Production Supervisor, QA, etc.) can GET item masterlist")
    void anyAuthenticatedRole_CanGetItemMasterlist() {
        HttpServletRequest req = mockAuthenticatedRequestOnly();
        UUID itemId = UUID.randomUUID();

        when(inventoryService.searchItems(null, null, null, null, null)).thenReturn(Collections.emptyList());
        when(inventoryService.getItemById(itemId)).thenReturn(new ItemResponse());

        ResponseEntity<ApiResponse> listResp = inventoryController.getItems(req, null, null, null, null, null);
        ResponseEntity<ApiResponse> detailResp = inventoryController.getItem(req, itemId);

        assertEquals(HttpStatus.OK, listResp.getStatusCode());
        assertEquals(HttpStatus.OK, detailResp.getStatusCode());
    }

    @Test
    @DisplayName("Unauthenticated requests cannot GET item masterlist")
    void unauthenticated_CannotGetItemMasterlist() {
        HttpServletRequest req = mock(HttpServletRequest.class);

        ResponseEntity<ApiResponse> listResp = inventoryController.getItems(req, null, null, null, null, null);
        ResponseEntity<ApiResponse> detailResp = inventoryController.getItem(req, UUID.randomUUID());

        assertEquals(HttpStatus.FORBIDDEN, listResp.getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, detailResp.getStatusCode());
        verifyNoInteractions(inventoryService);
    }

    @Test
    @DisplayName("Non-inventory roles remain forbidden from modifying items or accessing other inventory endpoints")
    void nonInventoryRoles_CannotWriteItemsOrAccessOtherInventoryEndpoints() {
        for (String roleName : List.of("Production Supervisor", "Employee", "Line Leader", "QA")) {
            HttpServletRequest req = mockRequestWithRole(roleName);
            UUID itemId = UUID.randomUUID();

            assertEquals(HttpStatus.FORBIDDEN, inventoryController.createItem(req, new ItemCreateRequest()).getStatusCode());
            assertEquals(HttpStatus.FORBIDDEN, inventoryController.updateItem(req, itemId, new ItemUpdateRequest()).getStatusCode());
            assertEquals(HttpStatus.FORBIDDEN, inventoryController.deleteItem(req, itemId).getStatusCode());
            assertEquals(HttpStatus.FORBIDDEN, inventoryController.getCategories(req, true).getStatusCode());
            assertEquals(HttpStatus.FORBIDDEN, inventoryController.getAssets(req, null, null, null, null, null).getStatusCode());
        }
        verifyNoInteractions(inventoryService);
    }

    @Test
    @DisplayName("Inventory role retains full access to GET item masterlist and other inventory views")
    void inventoryRole_RetainsAccess() {
        HttpServletRequest req = mockRequestWithRole("Inventory");
        when(inventoryService.searchItems(null, null, null, null, null)).thenReturn(Collections.emptyList());
        when(inventoryService.getAllCategories(null)).thenReturn(Collections.emptyList());

        assertEquals(HttpStatus.OK, inventoryController.getItems(req, null, null, null, null, null).getStatusCode());
        assertEquals(HttpStatus.OK, inventoryController.getCategories(req, null).getStatusCode());
    }

    @Test
    @DisplayName("Paginated item masterlist endpoint enforces authentication and delegates paging params")
    void getItemsPaged_EnforcesAuthAndReturnsPagedResponse() {
        HttpServletRequest unauthReq = mock(HttpServletRequest.class);
        assertEquals(
                HttpStatus.FORBIDDEN,
                inventoryController.getItemsPaged(unauthReq, null, null, null, null, null, 0, 50, "itemCode", "asc").getStatusCode());

        HttpServletRequest authReq = mockAuthenticatedRequestOnly();
        PagedResponse<ItemResponse> mockPage = new PagedResponse<>(
                Collections.emptyList(), 0, 50, 2000L, 40, true, false, true, false, "itemCode", "asc");
        when(inventoryService.searchItemsPaged(null, null, null, "gloves", null, 0, 50, "itemCode", "asc"))
                .thenReturn(mockPage);

        ResponseEntity<ApiResponse> resp = inventoryController.getItemsPaged(
                authReq, null, null, null, "gloves", null, 0, 50, "itemCode", "asc");
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(mockPage, resp.getBody().getData());
    }
}
