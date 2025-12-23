package com.upnbiblioteca.service;

import com.upnbiblioteca.model.Usuario;
import com.upnbiblioteca.repository.UsuarioRepository;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de UsuarioService (versión CRUD)
 * Compatible con el modelo Usuario actual.
 */
@DisplayName("Pruebas unitarias básicas de UsuarioService")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    @Order(1)
    @DisplayName("CP-001: Obtener todos los usuarios")
    void testObtenerTodosLosUsuarios() {
        System.out.println("\n=== Ejecutando CP-001: Obtener todos los usuarios ===");

        Usuario u1 = new Usuario();
        u1.setId(1L);
        u1.setUsername("user1");
        u1.setPassword("123");
        u1.setNombre("Juan Pérez");
        u1.setDni("12345678");
        u1.setEmail("user1@upn.pe");

        Usuario u2 = new Usuario();
        u2.setId(2L);
        u2.setUsername("user2");
        u2.setPassword("456");
        u2.setNombre("María Gómez");
        u2.setDni("87654321");
        u2.setEmail("user2@upn.pe");

        List<Usuario> lista = Arrays.asList(u1, u2); // ✅ compatible con todas las versiones de Java

        when(usuarioRepository.findAll()).thenReturn(lista);

        List<Usuario> resultado = usuarioService.obtenerTodosLosUsuarios();

        assertEquals(2, resultado.size());
        verify(usuarioRepository, times(1)).findAll();

        System.out.println("✓ CP-001 PASSED: Se obtuvieron " + resultado.size() + " usuarios.");
    }

    @Test
    @Order(2)
    @DisplayName("CP-002: Guardar usuario correctamente")
    void testGuardarUsuario() {
        System.out.println("\n=== Ejecutando CP-002: Guardar usuario ===");

        Usuario nuevo = new Usuario();
        nuevo.setId(3L);
        nuevo.setUsername("nuevo");
        nuevo.setDni("11223344");
        nuevo.setEmail("nuevo@upn.pe");

        when(usuarioRepository.save(any(Usuario.class))).thenReturn(nuevo);

        usuarioService.save(nuevo);

        verify(usuarioRepository, times(1)).save(nuevo);
        System.out.println("✓ CP-002 PASSED: Usuario guardado correctamente.");
    }

    @Test
    @Order(3)
    @DisplayName("CP-003: Obtener usuario por ID existente")
    void testObtenerUsuarioPorId() {
        System.out.println("\n=== Ejecutando CP-003: Obtener usuario por ID ===");

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("user1");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        Usuario resultado = usuarioService.obtenerUsuarioPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(usuarioRepository, times(1)).findById(1L);

        System.out.println("✓ CP-003 PASSED: Usuario encontrado con ID 1.");
    }

    @Test
    @Order(4)
    @DisplayName("CP-004: Obtener usuario por ID inexistente devuelve null")
    void testObtenerUsuarioPorIdInexistente() {
        System.out.println("\n=== Ejecutando CP-004: ID inexistente ===");

        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        Usuario resultado = usuarioService.obtenerUsuarioPorId(999L);

        assertNull(resultado);
        verify(usuarioRepository, times(1)).findById(999L);

        System.out.println("✓ CP-004 PASSED: ID inexistente manejado correctamente.");
    }

    @Test
    @Order(5)
    @DisplayName("CP-005: Eliminar usuario por ID")
    void testEliminarUsuario() {
        System.out.println("\n=== Ejecutando CP-005: Eliminar usuario ===");

        doNothing().when(usuarioRepository).deleteById(1L);

        usuarioService.deleteById(1L);

        verify(usuarioRepository, times(1)).deleteById(1L);

        System.out.println("✓ CP-005 PASSED: Usuario eliminado correctamente.");
    }

    @Test
    @Order(6)
    @DisplayName("CP-006: Verificar existencia de usuario por username")
    void testExistsByUsername() {
        System.out.println("\n=== Ejecutando CP-006: ExistsByUsername ===");

        when(usuarioRepository.existsByUsername("juan")).thenReturn(true);

        boolean existe = usuarioService.existsByUsername("juan");

        assertTrue(existe);
        verify(usuarioRepository, times(1)).existsByUsername("juan");

        System.out.println("✓ CP-006 PASSED: Username detectado como existente.");
    }

    @Test
    @Order(7)
    @DisplayName("CP-007: Buscar usuario por username")
    void testFindByUsername() {
        System.out.println("\n=== Ejecutando CP-007: FindByUsername ===");

        Usuario usuario = new Usuario();
        usuario.setUsername("admin");

        when(usuarioRepository.findByUsernameIgnoreCase("admin")).thenReturn(usuario);

        Usuario resultado = usuarioService.findByUsername("admin");

        assertNotNull(resultado);
        assertEquals("admin", resultado.getUsername());
        verify(usuarioRepository, times(1)).findByUsernameIgnoreCase("admin");

        System.out.println("✓ CP-007 PASSED: Usuario encontrado por username.");
    }

    @Test
    @Order(8)
    @DisplayName("CP-008: Buscar usuario por DNI existente")
    void testFindByDni() {
        System.out.println("\n=== Ejecutando CP-008: FindByDNI ===");

        Usuario usuario = new Usuario();
        usuario.setDni("12345678");

        when(usuarioRepository.findByDni("12345678")).thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado = usuarioService.findByDni("12345678");

        assertTrue(resultado.isPresent());
        verify(usuarioRepository, times(1)).findByDni("12345678");

        System.out.println("✓ CP-008 PASSED: Usuario encontrado por DNI.");
    }

    @Test
    @Order(9)
    @DisplayName("CP-009: Verificar si usuario está inscrito por DNI")
    void testEstaInscrito() {
        System.out.println("\n=== Ejecutando CP-009: estaInscrito ===");

        when(usuarioRepository.findByDni("87654321")).thenReturn(Optional.of(new Usuario()));

        boolean inscrito = usuarioService.estaInscrito("87654321");

        assertTrue(inscrito);
        verify(usuarioRepository, times(1)).findByDni("87654321");

        System.out.println("✓ CP-009 PASSED: Usuario marcado como inscrito.");
    }
}
