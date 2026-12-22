package pdev.com.agenda.domain.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import pdev.com.agenda.domain.entity.DocumentoPdf;
import pdev.com.agenda.domain.entity.Role;
import pdev.com.agenda.domain.entity.UserInfo;
import pdev.com.agenda.domain.enuns.RoleEnum;
import pdev.com.agenda.domain.repository.DocumentoPdfRepository;
import pdev.com.agenda.domain.repository.UserInfoRepository;
import pdev.com.agenda.domain.repository.UserLoginRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentosGeraisPdfServiceTest {

    @Mock
    private DocumentoPdfRepository documentoPdfRepository;

    @Mock
    private UserInfoRepository usuarioRepository;

    @Mock
    private UserLoginRepository userLoginRepository;

    @InjectMocks
    private DocumentosGeraisPdfService service;

    @Test
    void studentCannotDeleteOwnDocument() {
        when(userLoginRepository.findByUserName("student")).thenReturn(Optional.of(user(10L, RoleEnum.ROLE_USER)));

        assertThrows(AccessDeniedException.class, () -> service.deletarPorId(1L, "student"));

        verify(documentoPdfRepository, never()).findById(1L);
    }

    @Test
    void studentCannotListAnotherUsersDocuments() {
        when(userLoginRepository.findByUserName("student")).thenReturn(Optional.of(user(10L, RoleEnum.ROLE_USER)));

        assertThrows(
                AccessDeniedException.class,
                () -> service.buscarPorUserIdETipo(20L, "identityDocuments", "student"));

        verify(documentoPdfRepository, never()).findAllByUserInfoIdAndTipoDocumento(20L, "identityDocuments");
    }

    @Test
    void administratorCanDeleteAnotherUsersDocument() {
        DocumentoPdf document = documentOwnedBy(20L);
        when(documentoPdfRepository.findById(1L)).thenReturn(Optional.of(document));
        when(userLoginRepository.findByUserName("admin")).thenReturn(Optional.of(user(10L, RoleEnum.ROLE_ADMIN)));

        service.deletarPorId(1L, "admin");

        verify(documentoPdfRepository).delete(document);
    }

    @Test
    void allowsFiftiethDocumentForAType() throws Exception {
        UserInfo student = user(10L, RoleEnum.ROLE_USER);
        when(userLoginRepository.findByUserName("student")).thenReturn(Optional.of(student));
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(student));
        when(documentoPdfRepository.countByUserInfoIdAndTipoDocumento(10L, "identityDocuments"))
                .thenReturn(49L);

        service.salvarPdf(
                10L,
                "identityDocuments",
                new MockMultipartFile("file", "identity.pdf", "application/pdf", new byte[] {1}),
                "student");

        verify(documentoPdfRepository).save(any(DocumentoPdf.class));
    }

    @Test
    void rejectsFiftyFirstDocumentForAType() {
        UserInfo student = user(10L, RoleEnum.ROLE_USER);
        when(userLoginRepository.findByUserName("student")).thenReturn(Optional.of(student));
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(student));
        when(documentoPdfRepository.countByUserInfoIdAndTipoDocumento(10L, "identityDocuments"))
                .thenReturn(50L);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.salvarPdf(
                        10L,
                        "identityDocuments",
                        new MockMultipartFile("file", "identity.pdf", "application/pdf", new byte[] {1}),
                        "student"));

        verify(documentoPdfRepository, never()).save(any(DocumentoPdf.class));
    }

    private DocumentoPdf documentOwnedBy(Long userId) {
        DocumentoPdf document = new DocumentoPdf();
        document.setUserInfo(user(userId, RoleEnum.ROLE_USER));
        return document;
    }

    private UserInfo user(Long id, RoleEnum roleName) {
        Role role = new Role();
        role.setName(roleName);

        UserInfo user = new UserInfo();
        user.setId(id);
        user.setRole(role);
        return user;
    }
}
