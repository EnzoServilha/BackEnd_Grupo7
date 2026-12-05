package sptech.school.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sptech.school.dto.dashboard.PrecosMediosDto;
import sptech.school.dto.item.ItemRequestDto;
import sptech.school.dto.item.ItemResponseDto;
import sptech.school.dto.usuario.UsuarioResponseDto;
import sptech.school.entity.Item;
import sptech.school.mapper.ItemMapper;
import sptech.school.service.ItemService;
import sptech.school.service.UsuarioService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/itens")
@Validated
public class ItemController {

    // Códigos de peça costumam ter / # + ( ) , : & etc. A regex antiga (só letras, números,
    // espaço e . _ @ -) rejeitava essas buscas com 400.
    private static final String REGEX_BUSCA = "^[\\p{L}\\p{N}\\s._@/#+(),:;&*'\\-]+$";

    private final ItemService itemService;
    private final UsuarioService usuarioService;

    public ItemController(ItemService itemService, UsuarioService usuarioService) {
        this.itemService = itemService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<Page<ItemResponseDto>> listarTodos(
            @ParameterObject
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {

        Page<Item> itemPage = itemService.listarTodos(pageable);

        if (itemPage.isEmpty()) return ResponseEntity.noContent().build();

        Page<ItemResponseDto> responsePage = itemPage.map(ItemMapper::toResponseDto);

        return ResponseEntity.ok(responsePage);
    }

    @GetMapping("/administracao")
    public ResponseEntity<List<ItemResponseDto>> listarAdministrativo(
            @RequestParam(defaultValue = "todos") String ativo) {
        return ResponseEntity.ok(ItemMapper.toResponseDtoList(itemService.listarAdministrativo(ativo)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponseDto> buscarPorId(@PathVariable Integer id) {
        Item item = itemService.buscarPorId(id);
        return ResponseEntity.ok(ItemMapper.toResponseDto(item));
    }

    @GetMapping("/codigo/{codigoInterno}")
    public ResponseEntity<ItemResponseDto> buscarPorCodigoInterno(
            @PathVariable
            @NotBlank
            @Size(max = 50)
            @Pattern(regexp = REGEX_BUSCA)
            String codigoInterno) {
        Item item = itemService.buscarPorCodigoInterno(codigoInterno);
        return ResponseEntity.ok(ItemMapper.toResponseDto(item));
    }

    @GetMapping("/marca/{marca}")
    public ResponseEntity<List<ItemResponseDto>> listarPorMarca(
            @PathVariable
            @NotBlank
            @Size(max = 50)
            @Pattern(regexp = REGEX_BUSCA)
            String marca) {
        List<Item> itens = itemService.listarPorMarca(marca);
        if (itens.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(ItemMapper.toResponseDtoList(itens));
    }

    @GetMapping("/pesquisar")
    public ResponseEntity<List<ItemResponseDto>> pesquisar(
            @RequestParam
            @NotBlank
            @Size(max = 100)
            @Pattern(regexp = REGEX_BUSCA)
            String termo) {
        List<Item> itens = itemService.pesquisar(termo);
        if (itens.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(ItemMapper.toResponseDtoList(itens));
    }

    @GetMapping("/por-codigo-associado")
    public ResponseEntity<List<ItemResponseDto>> buscarPorCodigoAssociado(
            @RequestParam
            @NotBlank
            @Size(max = 100)
            @Pattern(regexp = REGEX_BUSCA)
            String codigo) {
        List<Item> itens = itemService.buscarPorCodigoAssociado(codigo);
        if (itens.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(ItemMapper.toResponseDtoList(itens));
    }

    @PostMapping
    public ResponseEntity<ItemResponseDto> cadastrar(@RequestBody @Valid ItemRequestDto request) {
        UsuarioResponseDto logado = usuarioService.buscarUsuarioLogado();
        usuarioService.verificarAcesso(logado);

        Item item = ItemMapper.toEntity(request);
        Item salvo = itemService.cadastrar(item, request.codigosAssociadosIds(), request.itensSimilaresIds());
        return ResponseEntity.created(null).body(ItemMapper.toResponseDto(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemResponseDto> atualizar(
            @PathVariable Integer id,
            @RequestBody @Valid ItemRequestDto request) {
        UsuarioResponseDto logado = usuarioService.buscarUsuarioLogado();
        usuarioService.verificarAcesso(logado);

        Item item = ItemMapper.toEntity(request);
        Item atualizado = itemService.atualizar(id, item, request.codigosAssociadosIds(), request.itensSimilaresIds());
        return ResponseEntity.ok(ItemMapper.toResponseDto(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id, Authentication authentication) {
        UsuarioResponseDto logado = usuarioService.buscarUsuarioLogado();
        usuarioService.verificarAcesso(logado);

        itemService.desativar(id, usuarioService.buscarAtivoPorEmail(authentication.getName()));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/desativacao")
    public ResponseEntity<Void> desativar(@PathVariable Integer id, Authentication authentication) {
        UsuarioResponseDto logado = usuarioService.buscarUsuarioLogado();
        usuarioService.verificarAcesso(logado);

        itemService.desativar(id, usuarioService.buscarAtivoPorEmail(authentication.getName()));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativacao")
    public ResponseEntity<Void> reativar(@PathVariable Integer id) {
        UsuarioResponseDto logado = usuarioService.buscarUsuarioLogado();
        usuarioService.verificarAcesso(logado);

        itemService.reativar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{itemId}/codigos-associados/{codigoAssociadoId}")
    public ResponseEntity<ItemResponseDto> adicionarCodigoAssociado(
            @PathVariable Integer itemId,
            @PathVariable Integer codigoAssociadoId) {
        UsuarioResponseDto logado = usuarioService.buscarUsuarioLogado();
        usuarioService.verificarAcesso(logado);

        Item item = itemService.adicionarCodigoAssociado(itemId, codigoAssociadoId);
        return ResponseEntity.ok(ItemMapper.toResponseDto(item));
    }

    @DeleteMapping("/{itemId}/codigos-associados/{codigoAssociadoId}")
    public ResponseEntity<Void> removerCodigoAssociado(@PathVariable Integer itemId,
                                                       @PathVariable Integer codigoAssociadoId) {
        UsuarioResponseDto logado = usuarioService.buscarUsuarioLogado();
        usuarioService.verificarAcesso(logado);

        itemService.removerCodigoAssociado(itemId, codigoAssociadoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ItemResponseDto>> pesquisarEFiltrar(
            @RequestParam(required = false) String codigoAssociado,
            @RequestParam(required = false) String codigoInterno,
            @RequestParam(required = false) String localizacao,
            @RequestParam(required = false) String ncm,
            @RequestParam(required = false) String inscricaoNacional,
            @RequestParam(required = false) List<String> marca,
            @RequestParam(required = false) LocalDate dataCadastroInicial,
            @RequestParam(required = false) LocalDate dataCadastroFinal,
            @RequestParam(required = false) Integer anoCadastroInicial,
            @RequestParam(required = false) Integer anoCadastroFinal
    ){
        List<ItemResponseDto> resultados = itemService.pesquisarFiltro(
                codigoAssociado, codigoInterno, localizacao, ncm, inscricaoNacional, marca,
                dataCadastroInicial, dataCadastroFinal, anoCadastroInicial, anoCadastroFinal
        );

        return ResponseEntity.ok(resultados);
    }

    @GetMapping("/{id}/precos-medios")
    public ResponseEntity<PrecosMediosDto> getPrecosMedios(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(itemService.obterPrecosMedios(id));
    }
}