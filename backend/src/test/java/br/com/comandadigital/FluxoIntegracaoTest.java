package br.com.comandadigital;

import br.com.comandadigital.model.*;
import br.com.comandadigital.repository.*;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Fluxo ponta a ponta da API com H2 (profile test, Flyway desligado):
 * auth, cardápio, pedido com baixa/estorno, RBAC, ficha/custo, compra e dashboard.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FluxoIntegracaoTest {

    @Autowired MockMvc mockMvc;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired CategoriaRepository categoriaRepository;
    @Autowired IngredienteRepository ingredienteRepository;
    @Autowired PratoRepository pratoRepository;
    @Autowired FichaTecnicaRepository fichaRepository;
    @Autowired EstoqueMovimentacaoRepository movimentacaoRepository;
    @Autowired PasswordEncoder passwordEncoder;

    private Usuario admin;
    private Categoria categoria;
    private Ingrediente blend;
    private Prato hamburguer;

    @BeforeEach
    void preparar() {
        admin = criarUsuario("Admin", "admin@email.com", Perfil.ADMIN);
        criarUsuario("Gerente", "gerente@email.com", Perfil.GERENTE);
        criarUsuario("Cozinheiro", "cozinheiro@email.com", Perfil.COZINHEIRO);
        criarUsuario("Cliente", "cliente@email.com", Perfil.CLIENTE);
        criarUsuario("Outro Cliente", "outro@email.com", Perfil.CLIENTE);

        categoria = new Categoria();
        categoria.setNome("Lanches");
        categoria.setOrdem(1);
        categoriaRepository.save(categoria);

        blend = new Ingrediente();
        blend.setNome("Blend bovino");
        blend.setSku("ING-001");
        blend.setUnidadePadrao(Unidade.G);
        blend.setEstoqueMinimo(new BigDecimal("1000"));
        blend.setCustoUnitario(new BigDecimal("0.045"));
        ingredienteRepository.save(blend);
        entradaEstoque(blend, "10000");

        hamburguer = new Prato();
        hamburguer.setCategoria(categoria);
        hamburguer.setNome("Hambúrguer Artesanal");
        hamburguer.setPrecoVenda(new BigDecimal("39.90"));
        hamburguer.setTempoPreparoMin(25);
        hamburguer.setStatus(StatusPrato.ATIVO);
        pratoRepository.save(hamburguer);

        FichaTecnica ficha = new FichaTecnica();
        ficha.setPrato(hamburguer);
        ficha.setRendimento(1);
        FichaTecnicaItem item = new FichaTecnicaItem();
        item.setFichaTecnica(ficha);
        item.setIngrediente(blend);
        item.setQuantidade(new BigDecimal("180"));
        item.setUnidade(Unidade.G);
        item.setFatorCorrecao(BigDecimal.ONE);
        ficha.getItens().add(item);
        fichaRepository.save(ficha);
    }

    private Usuario criarUsuario(String nome, String email, Perfil perfil) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenhaHash(passwordEncoder.encode("senha123"));
        u.setPerfil(perfil);
        u.setEndereco("Rua Exemplo, 100");
        return usuarioRepository.save(u);
    }

    private void entradaEstoque(Ingrediente ingrediente, String quantidade) {
        EstoqueMovimentacao mov = new EstoqueMovimentacao();
        mov.setIngrediente(ingrediente);
        mov.setTipo(TipoMovimentacao.ENTRADA);
        mov.setQuantidade(new BigDecimal(quantidade));
        mov.setMotivo(MotivoMovimentacao.AJUSTE);
        mov.setUsuario(admin);
        movimentacaoRepository.save(mov);
    }

    private String token(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"senha123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private String bearer(String email) throws Exception {
        return "Bearer " + token(email);
    }

    private long criarPedidoCliente(int quantidade) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/pedidos")
                        .header("Authorization", bearer("cliente@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\":[{\"pratoId\":" + hamburguer.getId()
                                + ",\"quantidade\":" + quantidade
                                + "}],\"formaPagamento\":\"PIX\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RECEBIDO"))
                .andReturn();
        return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    @Test
    void loginRegisterEEmailDuplicado() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@email.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").exists())
                .andExpect(jsonPath("$.mensagem").exists());

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Novo\",\"email\":\"novo@email.com\",\"senha\":\"senha123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.perfil").value("CLIENTE"))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist());

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Novo\",\"email\":\"novo@email.com\",\"senha\":\"senha123\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cardapioPublicoSoAtivosComFiltro() throws Exception {
        mockMvc.perform(get("/api/cardapio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].nome").value("Hambúrguer Artesanal"));
        mockMvc.perform(get("/api/cardapio").param("categoriaId", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get("/api/cardapio/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Lanches"));
        mockMvc.perform(get("/api/cardapio/" + hamburguer.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void fluxoPedidoBaixaEstornoERbacCozinheiro() throws Exception {
        long pedidoId = criarPedidoCliente(2);

        // Cozinheiro não confirma (só CONFIRMADO->EM_PREPARO->PRONTO) nem acessa fornecedores
        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/status")
                        .header("Authorization", bearer("cozinheiro@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CONFIRMADO\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/fornecedores")
                        .header("Authorization", bearer("cozinheiro@email.com")))
                .andExpect(status().isForbidden());

        // Gerente confirma -> baixa 2 x 180g
        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/status")
                        .header("Authorization", bearer("gerente@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CONFIRMADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMADO"));
        assertEquals(0, new BigDecimal("9640").compareTo(movimentacaoRepository.saldo(blend.getId())));

        // Cozinheiro prepara
        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/status")
                        .header("Authorization", bearer("cozinheiro@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"EM_PREPARO\"}"))
                .andExpect(status().isOk());

        // Cliente não cancela após EM_PREPARO; gerente cancela com motivo e estorna
        mockMvc.perform(patch("/api/pedidos/" + pedidoId + "/cancelar")
                        .header("Authorization", bearer("cliente@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"mudei de ideia\"}"))
                .andExpect(status().isUnprocessableEntity());
        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/cancelar")
                        .header("Authorization", bearer("gerente@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"cliente desistiu\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"))
                .andExpect(jsonPath("$.motivoCancelamento").value("cliente desistiu"));
        assertEquals(0, new BigDecimal("10000").compareTo(movimentacaoRepository.saldo(blend.getId())));
    }

    @Test
    void pedidoSemEstoqueRetorna422ComFaltas() throws Exception {
        mockMvc.perform(post("/api/pedidos")
                        .header("Authorization", bearer("cliente@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\":[{\"pratoId\":" + hamburguer.getId() + ",\"quantidade\":100}]}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detalhes[0]", containsString("Blend bovino")));
    }

    @Test
    void clienteSoVeOsPropriosPedidosECancelaAntesDoPreparo() throws Exception {
        long pedidoId = criarPedidoCliente(1);
        mockMvc.perform(get("/api/pedidos/" + pedidoId)
                        .header("Authorization", bearer("outro@email.com")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/pedidos/meus")
                        .header("Authorization", bearer("cliente@email.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/pedidos/" + pedidoId + "/status")
                        .header("Authorization", bearer("cliente@email.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEBIDO"));
        mockMvc.perform(patch("/api/pedidos/" + pedidoId + "/cancelar")
                        .header("Authorization", bearer("cliente@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/pedidos/" + pedidoId + "/cancelar")
                        .header("Authorization", bearer("cliente@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\":\"pedido errado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
    }

    @Test
    void criarPratoComPayloadDoFrontend() throws Exception {
        // Payload exatamente como o formulario corrigido envia (novo prato INATIVO).
        mockMvc.perform(post("/api/admin/pratos")
                        .header("Authorization", bearer("admin@email.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Prato do Formulario\",\"descricao\":\"desc\",\"precoVenda\":25.90,"
                                + "\"categoriaId\":" + categoria.getId()
                                + ",\"tempoPreparoMin\":20,\"status\":\"INATIVO\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Prato do Formulario"))
                .andExpect(jsonPath("$.precoVenda").value(25.90))
                .andExpect(jsonPath("$.tempoPreparoMin").value(20))
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void uploadFotoPratoValidaTipoPermissaoEServePublico() throws Exception {
        long pratoId = hamburguer.getId();
        // PNG minimo (assinatura + IHDR vazio): o servico confere os magic bytes.
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "foto.png", "image/png", png);

        // Sem login e como cliente/cozinheiro: negado.
        mockMvc.perform(multipart("/api/admin/pratos/" + pratoId + "/foto").file(arquivo))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(multipart("/api/admin/pratos/" + pratoId + "/foto").file(arquivo)
                        .header("Authorization", bearer("cliente@email.com")))
                .andExpect(status().isForbidden());
        mockMvc.perform(multipart("/api/admin/pratos/" + pratoId + "/foto").file(arquivo)
                        .header("Authorization", bearer("cozinheiro@email.com")))
                .andExpect(status().isForbidden());

        // Tipo invalido (texto disfarcado de png): 400 em pt-BR.
        MockMultipartFile texto = new MockMultipartFile("arquivo", "foto.png", "image/png",
                "nao sou imagem".getBytes());
        mockMvc.perform(multipart("/api/admin/pratos/" + pratoId + "/foto").file(texto)
                        .header("Authorization", bearer("admin@email.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("JPEG, PNG ou WebP")));

        // Upload valido como gerente: fotoUrl passa a apontar para o endpoint.
        mockMvc.perform(multipart("/api/admin/pratos/" + pratoId + "/foto").file(arquivo)
                        .header("Authorization", bearer("gerente@email.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotoUrl", startsWith("/api/cardapio/" + pratoId + "/foto")));

        // GET publico serve os bytes com content-type de imagem.
        mockMvc.perform(get("/api/cardapio/" + pratoId + "/foto"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(png));

        // Prato sem foto: 404.
        mockMvc.perform(get("/api/cardapio/999999/foto"))
                .andExpect(status().isNotFound());
    }

    @Test
    void pratoAtivoExigeFichaEFatorMinimoECusto() throws Exception {
        String adminAuth = bearer("admin@email.com");
        MvcResult criado = mockMvc.perform(post("/api/admin/pratos")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoriaId\":" + categoria.getId()
                                + ",\"nome\":\"Novo Prato\",\"precoVenda\":20.00,\"status\":\"INATIVO\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long pratoId = ((Number) JsonPath.read(criado.getResponse().getContentAsString(), "$.id")).longValue();

        // Ativar sem ficha -> 422 (RN01)
        mockMvc.perform(put("/api/admin/pratos/" + pratoId)
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoriaId\":" + categoria.getId()
                                + ",\"nome\":\"Novo Prato\",\"precoVenda\":20.00,\"status\":\"ATIVO\"}"))
                .andExpect(status().isUnprocessableEntity());

        // Fator de correção < 1 -> 400 (RN08)
        mockMvc.perform(post("/api/admin/pratos/" + pratoId + "/ficha")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rendimento\":1,\"itens\":[{\"ingredienteId\":" + blend.getId()
                                + ",\"quantidade\":100,\"unidade\":\"G\",\"fatorCorrecao\":0.5}]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/admin/pratos/" + pratoId + "/ficha")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rendimento\":1,\"itens\":[{\"ingredienteId\":" + blend.getId()
                                + ",\"quantidade\":180,\"unidade\":\"G\",\"fatorCorrecao\":1.0}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.custo").value(8.1))
                .andExpect(jsonPath("$.alertaFoodCost").value(true));

        mockMvc.perform(get("/api/admin/pratos/" + pratoId + "/custo")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classificacaoFoodCost").value("VERMELHO"));
    }

    @Test
    void compraRecebimentoAtualizaCustoSaldoECotacao() throws Exception {
        String gerenteAuth = bearer("gerente@email.com");

        // CNPJ inválido -> 400 (RN07)
        mockMvc.perform(post("/api/admin/fornecedores")
                        .header("Authorization", gerenteAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"razaoSocial\":\"X\",\"cnpj\":\"11222333000182\"}"))
                .andExpect(status().isBadRequest());

        MvcResult fornecedor = mockMvc.perform(post("/api/admin/fornecedores")
                        .header("Authorization", gerenteAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"razaoSocial\":\"Distribuidora Sul\",\"cnpj\":\"11.222.333/0001-81\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long fornecedorId = ((Number) JsonPath.read(fornecedor.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(post("/api/admin/fornecedores/" + fornecedorId + "/produtos")
                        .header("Authorization", gerenteAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ingredienteId\":" + blend.getId() + ",\"preco\":0.045,\"unidadeVenda\":\"G\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/admin/cotacao/" + blend.getId())
                        .header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].preco").value(0.045));

        MvcResult compra = mockMvc.perform(post("/api/admin/compras")
                        .header("Authorization", gerenteAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fornecedorId\":" + fornecedorId + ",\"status\":\"ENVIADO\",\"itens\":[{\"ingredienteId\":"
                                + blend.getId() + ",\"quantidade\":5000,\"precoUnitario\":0.05}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorTotal").value(250.0))
                .andReturn();
        long compraId = ((Number) JsonPath.read(compra.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(post("/api/admin/compras/" + compraId + "/receber")
                        .header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEBIDO"));
        assertEquals(0, new BigDecimal("15000").compareTo(movimentacaoRepository.saldo(blend.getId())));
        assertEquals(0, new BigDecimal("0.05").compareTo(
                ingredienteRepository.findById(blend.getId()).orElseThrow().getCustoUnitario()));

        mockMvc.perform(get("/api/admin/fornecedores/" + fornecedorId + "/historico-precos")
                        .header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    void estoqueManualEDashboardEUsuariosSoAdmin() throws Exception {
        String gerenteAuth = bearer("gerente@email.com");
        mockMvc.perform(post("/api/admin/estoque/movimentacao")
                        .header("Authorization", gerenteAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ingredienteId\":" + blend.getId()
                                + ",\"tipo\":\"SAIDA\",\"quantidade\":500,\"motivo\":\"DESPERDICIO\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/admin/estoque/saldo").header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].saldo").value(9500));
        mockMvc.perform(get("/api/admin/estoque/movimentacoes").header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));

        criarPedidoCliente(1);
        mockMvc.perform(get("/api/admin/dashboard/resumo").header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPedidosDia").value(1));
        mockMvc.perform(get("/api/admin/dashboard/top-pratos").header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pratoNome").value("Hambúrguer Artesanal"));
        mockMvc.perform(get("/api/admin/dashboard/vendas-periodo").header("Authorization", gerenteAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPedidos").value(1));
        mockMvc.perform(get("/api/admin/dashboard/alertas").header("Authorization", gerenteAuth))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/usuarios").header("Authorization", gerenteAuth))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/usuarios").header("Authorization", bearer("admin@email.com")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/pedidos"))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Regressão: listagem admin de pedidos retornava 500 no PostgreSQL
     * (parâmetros anuláveis da JPQL sem tipo no bind). Sem filtros e com
     * filtros deve responder 200.
     */
    @Test
    void listarPedidosAdminSemEComFiltros() throws Exception {
        long pedidoId = criarPedidoCliente(1);
        String adminAuth = bearer("admin@email.com");

        mockMvc.perform(get("/api/admin/pedidos").header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value((int) pedidoId));
        mockMvc.perform(get("/api/admin/pedidos").header("Authorization", adminAuth)
                        .param("status", "RECEBIDO").param("canal", "SITE")
                        .param("dataInicio", "2000-01-01").param("dataFim", "2100-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/admin/pedidos").header("Authorization", adminAuth)
                        .param("status", "FINALIZADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get("/api/admin/pedidos").header("Authorization", bearer("cozinheiro@email.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }
}
