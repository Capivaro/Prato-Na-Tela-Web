package com.pratonatela;

import com.pratonatela.controller.*;
import com.pratonatela.database.Data;
import com.pratonatela.model.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({
    GostoController.class,
    TipoController.class,
    IngredienteController.class,
    ReceitaController.class,
    ConfigController.class
})
public class PratoNatelaTest {

    @Autowired
    private MockMvc mockMvc;

    private Gosto gosto1;
    private Tipo tipo1;
    private Ingrediente ingrediente1;
    private Receita receita1;

    @BeforeAll
    static void enableTestMode() {
        System.setProperty("test.mode", "true");
    }

    @BeforeEach
    void setUp() {
        gosto1 = new Gosto(1L, "Doce", "Sabores doces", 4.5);
        tipo1 = new Tipo(1L, "Sobremesa", "Pratos doces", 4.8);
        ingrediente1 = new Ingrediente(1L, "Açúcar", gosto1, 0.0, "Açúcar refinado", 5.99, 4.5);
        receita1 = new Receita(1L, "Pudim", tipo1, gosto1, "Pudim de leite", 25.90, 5.0);
        receita1.setSelecionada(false);
    }

    @Test
    void deveListarGostos() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(Data::listarGostos).thenReturn(List.of(gosto1));
            mockMvc.perform(get("/api/gostos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].nome").value("Doce"));
        }
    }

    @Test
    void deveBuscarGostoPorId() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.buscarGostoPorId(1L)).thenReturn(gosto1);
            mockMvc.perform(get("/api/gostos/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Doce"));
        }
    }

    @Test
    void deveCriarGosto() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            Gosto salvo = new Gosto(2L, "Amargo", "Sabores amargos", 3.0);
            dataMock.when(() -> Data.criarGosto(any(Gosto.class))).thenReturn(salvo);
            String json = "{\"nome\":\"Amargo\",\"especificacoes\":\"Sabores amargos\",\"nota\":3.0}";
            mockMvc.perform(post("/api/gostos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(2))
                    .andExpect(jsonPath("$.nome").value("Amargo"));
        }
    }

@Test
void deveAtualizarGosto() throws Exception {
    try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
        dataMock.when(() -> Data.buscarGostoPorId(1L)).thenReturn(gosto1);
                dataMock.when(() -> Data.atualizarGosto(eq(1L), any(Gosto.class)))
                .thenAnswer(inv -> null);
        
        Gosto gostoAtualizado = new Gosto(1L, "Doce Atualizado", "Novo", 4.9);
        dataMock.when(() -> Data.buscarGostoPorId(1L)).thenReturn(gostoAtualizado);
        
        String json = "{\"nome\":\"Doce Atualizado\",\"especificacoes\":\"Novo\",\"nota\":4.9}";
        mockMvc.perform(put("/api/gostos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Doce Atualizado"));
    }
}

    @Test
    void deveExcluirGosto() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.isGostoEmUso(1L)).thenReturn(false);
            dataMock.when(() -> Data.buscarGostoPorId(1L)).thenReturn(gosto1);
            dataMock.when(() -> Data.excluirGosto(1L)).thenAnswer(inv -> null);
            mockMvc.perform(delete("/api/gostos/1"))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void naoDeveExcluirGostoEmUso() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.isGostoEmUso(1L)).thenReturn(true);
            mockMvc.perform(delete("/api/gostos/1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Gosto está em uso por ingredientes."));
        }
    }

    @Test
    void deveListarTipos() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(Data::listarTipos).thenReturn(List.of(tipo1));
            mockMvc.perform(get("/api/tipos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].nome").value("Sobremesa"));
        }
    }

    @Test
    void deveCriarTipo() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            Tipo salvo = new Tipo(2L, "Entrada", "Antes do principal", 4.2);
            dataMock.when(() -> Data.criarTipo(any(Tipo.class))).thenReturn(salvo);
            String json = "{\"nome\":\"Entrada\",\"descricao\":\"Antes do principal\",\"nota\":4.2}";
            mockMvc.perform(post("/api/tipos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Entrada"));
        }
    }

    @Test
    void deveAtualizarTipo() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.buscarTipoPorId(1L)).thenReturn(tipo1);
            dataMock.when(() -> Data.atualizarTipo(eq(1L), any(Tipo.class)))
                    .thenAnswer(inv -> null);
            dataMock.when(() -> Data.buscarTipoPorId(1L)).thenReturn(tipo1);
            String json = "{\"nome\":\"Sobremesa Atualizada\",\"descricao\":\"Doces\",\"nota\":4.9}";
            mockMvc.perform(put("/api/tipos/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Sobremesa Atualizada"));
        }
    }

    @Test
    void deveExcluirTipo() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.isTipoEmUso(1L)).thenReturn(false);
            dataMock.when(() -> Data.buscarTipoPorId(1L)).thenReturn(tipo1);
            dataMock.when(() -> Data.excluirTipo(1L)).thenAnswer(inv -> null);
            mockMvc.perform(delete("/api/tipos/1"))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void deveListarIngredientes() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(Data::listarIngredientes).thenReturn(List.of(ingrediente1));
            mockMvc.perform(get("/api/ingredientes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].nome").value("Açúcar"));
        }
    }

    @Test
    void deveCriarIngrediente() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            Ingrediente salvo = new Ingrediente(2L, "Mel", gosto1, 0.0, "Mel puro", 12.0, 5.0);
            dataMock.when(() -> Data.criarIngrediente(any(Ingrediente.class))).thenReturn(salvo);
            dataMock.when(() -> Data.buscarGostoPorId(1L)).thenReturn(gosto1);
            String json = "{\"nome\":\"Mel\",\"gostoId\":1,\"desconto\":0,\"descricao\":\"Mel puro\",\"precoMedio\":12.0,\"nota\":5.0}";
            mockMvc.perform(post("/api/ingredientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Mel"));
        }
    }

    @Test
    void deveAtualizarIngrediente() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.buscarIngredientePorId(1L)).thenReturn(ingrediente1);
            dataMock.when(() -> Data.atualizarIngrediente(eq(1L), any(Ingrediente.class)))
                    .thenAnswer(inv -> null);
            dataMock.when(() -> Data.buscarIngredientePorId(1L)).thenReturn(ingrediente1);
            String json = "{\"nome\":\"Açúcar Mascavo\",\"gostoId\":1,\"desconto\":10,\"descricao\":\"Açúcar mascavo\",\"precoMedio\":6.99,\"nota\":4.8}";
            mockMvc.perform(put("/api/ingredientes/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Açúcar Mascavo"));
        }
    }

    @Test
    void deveExcluirIngrediente() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.isIngredienteEmUso(1L)).thenReturn(false);
            dataMock.when(() -> Data.buscarIngredientePorId(1L)).thenReturn(ingrediente1);
            dataMock.when(() -> Data.excluirIngrediente(1L)).thenAnswer(inv -> null);
            mockMvc.perform(delete("/api/ingredientes/1"))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void deveListarReceitas() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(Data::listarReceitas).thenReturn(List.of(receita1));
            mockMvc.perform(get("/api/receitas"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].nome").value("Pudim"));
        }
    }

    @Test
    void deveFiltrarReceitas() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.filtrarReceitas(any(), any(), any(), any()))
                    .thenReturn(List.of(receita1));
            mockMvc.perform(get("/api/receitas/filtrar?tipoId=1&gostoId=1&notaMin=4&precoMax=100"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].nome").value("Pudim"));
        }
    }

    @Test
    void deveCriarReceita() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.buscarTipoPorId(1L)).thenReturn(tipo1);
            dataMock.when(() -> Data.buscarGostoPorId(1L)).thenReturn(gosto1);
            dataMock.when(() -> Data.buscarIngredientePorId(1L)).thenReturn(ingrediente1);
            dataMock.when(() -> Data.criarReceita(any(Receita.class), anyList()))
                    .thenReturn(receita1);
            String json = "{" +
                    "\"nome\":\"Pudim\"," +
                    "\"tipoId\":1," +
                    "\"gostoId\":1," +
                    "\"descricao\":\"Pudim de leite\"," +
                    "\"precoMedio\":25.90," +
                    "\"nota\":5.0," +
                    "\"ingredientes\":[{\"ingredienteId\":1,\"quantidade\":\"1 lata\",\"observacoes\":\"Leite condensado\"}]" +
                    "}";
            mockMvc.perform(post("/api/receitas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Pudim"));
        }
    }

    @Test
    void deveAtualizarReceita() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.buscarReceitaPorId(1L)).thenReturn(receita1);
            dataMock.when(() -> Data.buscarTipoPorId(1L)).thenReturn(tipo1);
            dataMock.when(() -> Data.buscarGostoPorId(1L)).thenReturn(gosto1);
            dataMock.when(() -> Data.buscarIngredientePorId(1L)).thenReturn(ingrediente1);
            dataMock.when(() -> Data.atualizarReceita(eq(1L), any(Receita.class), anyList()))
                    .thenAnswer(inv -> null);
            dataMock.when(() -> Data.buscarReceitaPorId(1L)).thenReturn(receita1);
            String json = "{" +
                    "\"nome\":\"Pudim Atualizado\"," +
                    "\"tipoId\":1," +
                    "\"gostoId\":1," +
                    "\"descricao\":\"Pudim com calda\"," +
                    "\"precoMedio\":29.90," +
                    "\"nota\":4.9," +
                    "\"ingredientes\":[{\"ingredienteId\":1,\"quantidade\":\"1 lata\",\"observacoes\":\"Leite condensado\"}]" +
                    "}";
            mockMvc.perform(put("/api/receitas/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Pudim Atualizado"));
        }
    }

    @Test
    void deveSelecionarReceita() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.selecionarReceita(1L, true)).thenAnswer(inv -> null);
            String json = "{\"selecionada\":true}";
            mockMvc.perform(patch("/api/receitas/1/selecionar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void deveExcluirReceita() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.excluirReceita(1L)).thenAnswer(inv -> null);
            mockMvc.perform(delete("/api/receitas/1"))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void deveObterSaldo() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(Data::getSaldo).thenReturn(150.0);
            mockMvc.perform(get("/api/config"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.saldo").value(150.0));
        }
    }

    @Test
    void deveAtualizarSaldo() throws Exception {
        try (MockedStatic<Data> dataMock = mockStatic(Data.class)) {
            dataMock.when(() -> Data.setSaldo(200.0)).thenAnswer(inv -> null);
            String json = "{\"saldo\":200.0}";
            mockMvc.perform(put("/api/config")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.saldo").value(200.0));
        }
    }
}