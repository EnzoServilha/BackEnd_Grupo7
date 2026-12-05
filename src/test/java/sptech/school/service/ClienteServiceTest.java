package sptech.school.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import sptech.school.dto.cliente.ClienteRequestDto;
import sptech.school.dto.cliente.ClienteResponseDtoPaginacao;
import sptech.school.entity.Cliente;
import sptech.school.entity.Endereco;
import sptech.school.exception.EntidadeNaoEncontradaException;
import sptech.school.mapper.ClienteMapper;
import sptech.school.repository.ClienteRepository;
import sptech.school.repository.EnderecoRepository;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)

public class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private EnderecoRepository enderecoRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    @DisplayName("Lista até 100 clientes inativos mais recentes para reativação")
    void listarClientesInativosMaisRecentes() {
        Cliente cliente = new Cliente();
        cliente.setId(100);
        cliente.setAtivo(false);
        Mockito.when(clienteRepository.findTop100ByAtivoFalseOrderByIdDesc())
                .thenReturn(List.of(cliente));

        List<Cliente> resultado = clienteService.listarAdministrativo("false");

        Assertions.assertEquals(1, resultado.size());
        Assertions.assertEquals(Integer.valueOf(100), resultado.get(0).getId());
        Mockito.verify(clienteRepository).findTop100ByAtivoFalseOrderByIdDesc();
        Mockito.verify(clienteRepository, Mockito.never()).findAll();
    }


    @Nested
    @DisplayName("Função Atualizar")
    class AtualizarTeste {

        @Test
        @DisplayName("Deve atualizar corretamente o cliente")
        void deveAtualizar() {

            ClienteRequestDto clientePassado = new ClienteRequestDto("Empresa", "contato", "18487221801", "98452-7389",
                    "teste@email.com", "", 1);

            Integer id = 1;

            Cliente entidade = ClienteMapper.toEntity(clientePassado);

            entidade.setId(id);


            Endereco endereco = new Endereco();

            endereco.setId(1);

            Mockito.when(clienteRepository.findById(1))
                    .thenReturn(Optional.of(entidade));

            Mockito.when(enderecoRepository.findById(clientePassado.enderecoId()))
                    .thenReturn(Optional.of(endereco));


            Mockito.when(clienteRepository.save(Mockito.any(Cliente.class)))
                    .thenReturn(entidade);


            ClienteResponseDtoPaginacao resultado = clienteService.atualizar(clientePassado, id);

            Assertions.assertEquals(ClienteMapper.toResponseDto(entidade), resultado);

        }

        @Test
        @DisplayName("Deve lançar EntidadeNaoEncontradaException se nãoa char o cliente")
        void lancarEntidadeNaoEncontradaException() {

            Integer id = 1;

            ClienteRequestDto clientePassado = new ClienteRequestDto(
                    "Empresa de Teste LTDA",
                    "João da Silva",
                    "18487221801",
                    "11984527389",
                    "teste@email.com",
                    "Observação de teste",
                    id
            );

            Mockito.when(clienteRepository.findById(2))
                    .thenReturn(Optional.empty());

            Assertions.assertThrows(EntidadeNaoEncontradaException.class, () -> clienteService.atualizar(clientePassado, 2));

        }

    }

    @Nested
    @DisplayName("Função cadastrar")
    class cadastrarCliente {
        @Test
        @DisplayName("Deve cadastrar corretamente")
        void cadastrarCorretamente() {

            Integer id = 1;


            ClienteRequestDto clientePassado = new ClienteRequestDto(
                    "Empresa de Teste LTDA",
                    "João da Silva",
                    "18487221801",
                    "11984527389",
                    "teste@email.com",
                    "Observação de teste",
                    id
            );

            Endereco endereco = new Endereco();

            endereco.setId(1);

            Cliente entidade = ClienteMapper.toEntity(clientePassado);


            Mockito.when(enderecoRepository.findById(clientePassado.enderecoId()))
                    .thenReturn(Optional.of(endereco));

            Mockito.when(clienteRepository.save(Mockito.any(Cliente.class)))
                    .thenReturn(entidade);


            ClienteResponseDtoPaginacao resposta = ClienteMapper.toResponseDto(entidade);


            Assertions.assertEquals(resposta, clienteService.cadastrar(clientePassado));

        }


    }

    @Nested
    @DisplayName("Teste do metodo preencher")
    class preencher {


        @Test
        @DisplayName("O preencher deve lançar EntidadeNaoEncontradaException se não achar o endereço correto")
        void preencherComEnderecoErrado() {

            ClienteRequestDto clientePassado = new ClienteRequestDto("Empresa", "contato", "18487221801", "98452-7389",
                    "teste@email.com", "", 1);

            Integer id = 1;

            Cliente entidade = ClienteMapper.toEntity(clientePassado);

            entidade.setId(id);

            Mockito.when(enderecoRepository.findById(clientePassado.enderecoId()))
                    .thenReturn(Optional.empty());


            Assertions.assertThrows(EntidadeNaoEncontradaException.class, () -> clienteService.preencher(entidade, clientePassado));

        }

        @Test
        @DisplayName("O preencher não deve fazer nada se o enderecoId for null")
        void preencherComEnderecoNull() {

            ClienteRequestDto clientePassado = new ClienteRequestDto("Empresa", "contato", "18487221801", "98452-7389",
                    "teste@email.com", "", null);

            Integer id = 1;

            Cliente entidade = ClienteMapper.toEntity(clientePassado);

            entidade.setId(id);


            clienteService.preencher(entidade, clientePassado);

            Assertions.assertNull(entidade.getEndereco());
        }
    }
}
