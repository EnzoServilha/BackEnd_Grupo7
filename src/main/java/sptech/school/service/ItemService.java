package sptech.school.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sptech.school.dto.dashboard.PrecosMediosDto;
import sptech.school.dto.fornecedor.FornecedorResponseDto;
import sptech.school.dto.item.ItemResponseDto;
import sptech.school.entity.CodigoAssociado;
import sptech.school.entity.Fornecedor;
import sptech.school.entity.Item;
import sptech.school.exception.EntidadeNaoEncontradaException;
import sptech.school.mapper.ItemMapper;
import sptech.school.repository.CodigoAssociadoRepository;
import sptech.school.repository.ItemRepository;
import sptech.school.util.BuscaSanitizer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CodigoAssociadoRepository codigoAssociadoRepository;

    public ItemService(ItemRepository itemRepository, CodigoAssociadoRepository codigoAssociadoRepository) {
        this.itemRepository = itemRepository;
        this.codigoAssociadoRepository = codigoAssociadoRepository;
    }

    public Page<Item> listarTodos(Pageable pageable) {
        Page<Item> itemPage = itemRepository.findAllByAtivoTrue(pageable);
        return itemPage;
        
    }

    public List<Item> listarAdministrativo(String ativo) {
        List<Item> itens = "false".equalsIgnoreCase(ativo)
                ? itemRepository.findTop100ByAtivoFalseOrderByIdDesc()
                : itemRepository.findAll();
        return FiltroAtivacao.filtrar(itens, ativo);
    }

    public Item buscarPorId(Integer id) {
        return itemRepository.findById(id)
            .filter(item -> Boolean.TRUE.equals(item.getAtivo()))
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Item", id));
    }

    public Item buscarPorCodigoInterno(String codigoInterno) {
        return itemRepository.findByCodigoInterno(codigoInterno)
            .filter(item -> Boolean.TRUE.equals(item.getAtivo()))
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Item", codigoInterno));
    }

    public List<Item> listarPorMarca(String marca) {
        return itemRepository.findByMarcaContainingIgnoreCase(
                BuscaSanitizer.escaparLike(marca)).stream()
            .filter(item -> Boolean.TRUE.equals(item.getAtivo())).toList();
    }

    public List<Item> pesquisar(String termo) {
        return itemRepository.pesquisarPorTermo(BuscaSanitizer.escaparLike(termo));
    }

    public List<Item> buscarPorCodigoAssociado(String codigo) {
        return itemRepository.buscarPorCodigoAssociado(BuscaSanitizer.escaparLike(codigo));
    }

    public Item cadastrar(Item item, List<Integer> codigosAssociadosIds, List<Integer> itensSimilaresIds) {
        item.setDataCadastro(LocalDateTime.now());

        if (codigosAssociadosIds != null && !codigosAssociadosIds.isEmpty()) {
                List<CodigoAssociado> codigos = codigoAssociadoRepository.findAllById(codigosAssociadosIds).stream()
                    .filter(codigo -> Boolean.TRUE.equals(codigo.getAtivo())).toList();
            if (codigos.size() != codigosAssociadosIds.size()) {
                throw new EntidadeNaoEncontradaException("Código Associado ativo", codigosAssociadosIds);
            }
            item.setCodigosAssociados(codigos);
        }

        if (itensSimilaresIds != null && !itensSimilaresIds.isEmpty()) {
                List<Item> similares = itemRepository.findAllById(itensSimilaresIds).stream()
                    .filter(similar -> Boolean.TRUE.equals(similar.getAtivo())).toList();
            if (similares.size() != itensSimilaresIds.size()) {
                throw new EntidadeNaoEncontradaException("Item similar ativo", itensSimilaresIds);
            }
            item.setItensSimilares(similares);
        }

        return itemRepository.save(item);
    }

    public Item atualizar(Integer id, Item itemAtualizado, List<Integer> codigosAssociadosIds, List<Integer> itensSimilaresIds) {
        Item item = buscarPorId(id);
        item.setCodigoInterno(itemAtualizado.getCodigoInterno());
        item.setMarca(itemAtualizado.getMarca());
        item.setAno(itemAtualizado.getAno());
        item.setDescricao(itemAtualizado.getDescricao());
        item.setLocalizacao(itemAtualizado.getLocalizacao());
        item.setNcm(itemAtualizado.getNcm());
        item.setInscricaoNacional(itemAtualizado.getInscricaoNacional());

        if (codigosAssociadosIds != null && !codigosAssociadosIds.isEmpty()) {
            List<CodigoAssociado> codigos = new ArrayList<>(codigoAssociadoRepository.findAllById(codigosAssociadosIds).stream()
                    .filter(codigo -> Boolean.TRUE.equals(codigo.getAtivo())).toList());
            if (codigos.size() != codigosAssociadosIds.size()) {
                throw new EntidadeNaoEncontradaException("Código Associado ativo", codigosAssociadosIds);
            }
            item.setCodigosAssociados(codigos);
        }

        if (itensSimilaresIds != null && !itensSimilaresIds.isEmpty()) {
            List<Item> similares = new ArrayList<>(itemRepository.findAllById(itensSimilaresIds).stream()
                    .filter(similar -> Boolean.TRUE.equals(similar.getAtivo())).toList());
            if (similares.size() != itensSimilaresIds.size()) {
                throw new EntidadeNaoEncontradaException("Item similar ativo", itensSimilaresIds);
            }
            item.setItensSimilares(similares);
        }

        return itemRepository.save(item);
    }

    @Transactional
    public void desativar(Integer id, sptech.school.entity.Usuario usuarioExecutor) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Item", id));
        item.desativar(usuarioExecutor);
        itemRepository.save(item);
    }

    public void deletar(Integer id) {
        desativar(id, null);
    }

    @Transactional
    public void reativar(Integer id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Item", id));
        item.reativar();
        itemRepository.save(item);
    }

    public Item adicionarCodigoAssociado(Integer itemId, Integer codigoAssociadoId) {
        Item item = itemRepository.findById(itemId)
            .filter(encontrado -> Boolean.TRUE.equals(encontrado.getAtivo()))
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Item", itemId));
        CodigoAssociado codigo = codigoAssociadoRepository.findById(codigoAssociadoId)
            .filter(encontrado -> Boolean.TRUE.equals(encontrado.getAtivo()))
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Código Associado", codigoAssociadoId));
        if (item.getCodigosAssociados() == null) {
            item.setCodigosAssociados(new ArrayList<>());
        }
        if (item.getCodigosAssociados().stream().noneMatch(c -> c.getId().equals(codigoAssociadoId))) {
            item.getCodigosAssociados().add(codigo);
        }
        return itemRepository.save(item);
    }

    public Item removerCodigoAssociado(Integer itemId, Integer codigoAssociadoId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Item", itemId));
        if (item.getCodigosAssociados() != null) {
            item.getCodigosAssociados().removeIf(c -> c.getId().equals(codigoAssociadoId));
        }
        return itemRepository.save(item);
    }

    public List<ItemResponseDto> pesquisarFiltro(
            String codigoAssociado, String codigoInterno, String localizacao,
            String ncm, String inscricaoNacional, List<String> marcas,
            LocalDate dataInicial, LocalDate dataFinal,
            Integer anoInicial, Integer anoFinal) {

        codigoAssociado = (codigoAssociado == null || codigoAssociado.isBlank()) ? null : codigoAssociado;
        codigoInterno = (codigoInterno == null || codigoInterno.isBlank()) ? null : codigoInterno;
        localizacao = (localizacao == null || localizacao.isBlank()) ? null : localizacao;
        ncm = (ncm == null || ncm.isBlank()) ? null : ncm;
        inscricaoNacional = (inscricaoNacional == null || inscricaoNacional.isBlank()) ? null : inscricaoNacional;
        List<String> marcasClean = (marcas == null || marcas.isEmpty()) ? null : marcas;

        List<Item> itens = itemRepository.pesquisarEFiltrar(
                codigoAssociado, codigoInterno, localizacao, ncm, inscricaoNacional,
                marcasClean, dataInicial, dataFinal
        );

        return ItemMapper.toResponseDtoList(itens);
    }
    public PrecosMediosDto obterPrecosMedios(Integer itemId) {
        BigDecimal compra = itemRepository.calcularPrecoMedioCompra(itemId);
        BigDecimal venda = itemRepository.calcularPrecoMedioVenda(itemId);
        return new PrecosMediosDto(compra != null ? compra : BigDecimal.ZERO,
                venda != null ? venda : BigDecimal.ZERO);
    }
}
