package br.com.comandadigital.service;

import br.com.comandadigital.dto.CardapioDTOs.PratoRequest;
import br.com.comandadigital.dto.CardapioDTOs.PratoResponse;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.Categoria;
import br.com.comandadigital.model.Prato;
import br.com.comandadigital.model.StatusPrato;
import br.com.comandadigital.model.PratoFoto;
import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.repository.PratoFotoRepository;
import br.com.comandadigital.repository.PratoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/** Cardápio público (só ATIVO, RN09) e CRUD admin de pratos. ATIVO exige ficha técnica (RN01). */
@Service
public class PratoService {

    /** Limite do upload de foto do prato. */
    public static final long FOTO_TAMANHO_MAXIMO = 5L * 1024 * 1024;
    private static final Map<String, byte[][]> FOTO_TIPOS = Map.of(
            "image/jpeg", new byte[][]{{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}},
            "image/png", new byte[][]{{(byte) 0x89, 0x50, 0x4E, 0x47}},
            "image/webp", new byte[][]{{'R', 'I', 'F', 'F'}});

    public record FotoPrato(String contentType, byte[] dados) {}

    private final PratoRepository repository;
    private final PratoFotoRepository fotoRepository;
    private final CategoriaService categoriaService;
    private final FichaTecnicaService fichaService;

    public PratoService(PratoRepository repository, PratoFotoRepository fotoRepository,
                        CategoriaService categoriaService, FichaTecnicaService fichaService) {
        this.repository = repository;
        this.fotoRepository = fotoRepository;
        this.categoriaService = categoriaService;
        this.fichaService = fichaService;
    }

    @Transactional(readOnly = true)
    public Page<PratoResponse> cardapio(Long categoriaId, Pageable pageable) {
        return repository.buscarCardapio(StatusPrato.ATIVO, categoriaId, pageable).map(PratoService::paraResponse);
    }

    @Transactional(readOnly = true)
    public PratoResponse detalheCardapio(Long id) {
        Prato prato = obter(id);
        if (prato.getStatus() != StatusPrato.ATIVO || prato.getCategoria().getStatus() != StatusRegistro.ATIVO) {
            throw NegocioException.naoEncontrado("Prato", id);
        }
        return paraResponse(prato);
    }

    @Transactional(readOnly = true)
    public Page<PratoResponse> listarAdmin(Pageable pageable) {
        return repository.findAll(pageable).map(PratoService::paraResponse);
    }

    @Transactional(readOnly = true)
    public PratoResponse buscarAdmin(Long id) { return paraResponse(obter(id)); }

    @Transactional
    public PratoResponse criar(PratoRequest request) {
        Prato prato = new Prato();
        aplicar(prato, request);
        validarAtivoComFicha(prato);
        return paraResponse(repository.save(prato));
    }

    @Transactional
    public PratoResponse atualizar(Long id, PratoRequest request) {
        Prato prato = obter(id);
        boolean temFotoEnviada = fotoRepository.existsById(id);
        aplicar(prato, request);
        if (temFotoEnviada) {
            String url = request.fotoUrl();
            if (url == null || url.isBlank() || url.startsWith("/api/cardapio/")) {
                prato.setFotoUrl(urlFotoEnviada(id));
            } else {
                fotoRepository.deleteById(id); // URL externa substitui a foto enviada
            }
        }
        validarAtivoComFicha(prato);
        return paraResponse(repository.save(prato));
    }

    @Transactional
    public void desativar(Long id) {
        Prato prato = obter(id);
        prato.setStatus(StatusPrato.INATIVO);
        repository.save(prato);
    }

    /** Upload de foto (ADMIN/GERENTE): valida tipo/tamanho e guarda no banco. */
    @Transactional
    public PratoResponse salvarFoto(Long id, MultipartFile arquivo) {
        Prato prato = obter(id);
        if (arquivo == null || arquivo.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Envie um arquivo de imagem (JPEG, PNG ou WebP)");
        }
        if (arquivo.getSize() > FOTO_TAMANHO_MAXIMO) {
            throw new NegocioException(HttpStatus.PAYLOAD_TOO_LARGE,
                    "Foto muito grande: o limite é 5 MB");
        }
        byte[] dados;
        try {
            dados = arquivo.getBytes();
        } catch (IOException e) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Não foi possível ler o arquivo enviado");
        }
        String contentType = detectarTipoFoto(dados);
        if (contentType == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST,
                    "Formato de imagem não aceito: envie JPEG, PNG ou WebP");
        }
        PratoFoto foto = fotoRepository.findById(id).orElseGet(PratoFoto::new);
        foto.setPrato(prato);
        foto.setContentType(contentType);
        foto.setDados(dados);
        fotoRepository.save(foto);
        prato.setFotoUrl(urlFotoEnviada(id));
        return paraResponse(repository.save(prato));
    }

    @Transactional(readOnly = true)
    public FotoPrato buscarFoto(Long id) {
        PratoFoto foto = fotoRepository.findById(id)
                .orElseThrow(() -> NegocioException.naoEncontrado("Foto do prato", id));
        return new FotoPrato(foto.getContentType(), foto.getDados());
    }

    private static String urlFotoEnviada(Long id) {
        return "/api/cardapio/" + id + "/foto?v=" + System.currentTimeMillis();
    }

    /** Confere a assinatura (magic bytes); não confia no Content-Type declarado. */
    private static String detectarTipoFoto(byte[] dados) {
        for (Map.Entry<String, byte[][]> tipo : FOTO_TIPOS.entrySet()) {
            for (byte[] assinatura : tipo.getValue()) {
                if (dados.length < assinatura.length) continue;
                boolean igual = true;
                for (int i = 0; i < assinatura.length; i++) {
                    if (dados[i] != assinatura[i]) { igual = false; break; }
                }
                if (igual) {
                    if ("image/webp".equals(tipo.getKey())
                            && !(dados.length >= 12 && dados[8] == 'W' && dados[9] == 'E'
                                 && dados[10] == 'B' && dados[11] == 'P')) {
                        continue;
                    }
                    return tipo.getKey();
                }
            }
        }
        return null;
    }

    public Prato obter(Long id) {
        return repository.findById(id).orElseThrow(() -> NegocioException.naoEncontrado("Prato", id));
    }

    private void validarAtivoComFicha(Prato prato) {
        if (prato.getStatus() == StatusPrato.ATIVO
                && (prato.getId() == null || !fichaService.pratoTemFichaComItens(prato.getId()))) {
            throw NegocioException.regra(
                    "Prato só pode ficar ATIVO com ficha técnica de ao menos 1 ingrediente (crie como INATIVO, monte a ficha e ative)");
        }
    }

    private void aplicar(Prato prato, PratoRequest r) {
        Categoria categoria = categoriaService.obter(r.categoriaId());
        prato.setCategoria(categoria);
        prato.setNome(r.nome().trim());
        prato.setDescricao(r.descricao());
        prato.setFotoUrl(r.fotoUrl());
        prato.setPrecoVenda(r.precoVenda());
        prato.setTempoPreparoMin(r.tempoPreparoMin());
        prato.setStatus(r.status() == null ? StatusPrato.INATIVO : r.status());
    }

    public static PratoResponse paraResponse(Prato p) {
        return new PratoResponse(p.getId(), p.getCategoria().getId(), p.getCategoria().getNome(), p.getNome(),
                p.getDescricao(), p.getFotoUrl(), p.getPrecoVenda(), p.getTempoPreparoMin(),
                p.getStatus(), p.getCreatedAt());
    }
}
