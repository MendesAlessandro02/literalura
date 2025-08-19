package com.alura.litealura.services;

import com.alura.litealura.api.ConsumoAPI;
import com.alura.litealura.dto.AutorDTO;
import com.alura.litealura.dto.LivroDTO;
import com.alura.litealura.dto.ResultadoLivrosDTO;
import com.alura.litealura.model.Autor;
import com.alura.litealura.model.Livro;
import com.alura.litealura.repository.AutorRepository;
import com.alura.litealura.repository.LivroRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LivroService {

    private final String ENDERECO = "https://gutendex.com/books/?search=";
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private AutorRepository autorRepository;

    public void buscarLivroPorTitulo(String titulo) {
        String json = consumoAPI.obterDados(ENDERECO + titulo.replace(" ", "+"));

        try {
            ResultadoLivrosDTO resultado = mapper.readValue(json, ResultadoLivrosDTO.class);
            List<LivroDTO> livrosDTO = resultado.getResults();

            if (livrosDTO.isEmpty()) {
                System.out.println("Nenhum livro encontrado com esse título.");
                return;
            }

            LivroDTO livroDTO = livrosDTO.get(0);

            AutorDTO autorDTO = livroDTO.getAuthors().get(0);
            Optional<Autor> autorExistente = autorRepository.findByNome(autorDTO.getName());

            Autor autor = autorExistente.orElseGet(() ->
                    autorRepository.save(new Autor(
                            autorDTO.getName(),
                            autorDTO.getBirth_year(),
                            autorDTO.getDeath_year()
                    ))
            );

            String idioma = livroDTO.getLanguages().isEmpty() ? "desconhecido" : livroDTO.getLanguages().get(0);

            Livro livro = new Livro(
                    livroDTO.getTitulo(),
                    idioma,
                    livroDTO.getTotalDownloads(),
                    autor
            );

            livroRepository.save(livro);
            System.out.println("Livro salvo com sucesso!");

        } catch (Exception e) {
            System.out.println("Erro ao buscar ou salvar o livro: " + e.getMessage());
        }
    }

    public void listarTodosOsLivros() {
        List<Livro> livros = livroRepository.findAll();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }
        livros.forEach(System.out::println);
    }

    public void listarLivrosPorIdioma(String idioma) {
        List<Livro> livros = livroRepository.findByIdioma(idioma);
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado no idioma: " + idioma);
            return;
        }
        livros.forEach(System.out::println);
    }

    public void listarAutores() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor cadastrado.");
            return;
        }
        autores.forEach(System.out::println);
    }

    public void listarAutoresVivosEmAno(int ano) {
        List<Autor> autores = autorRepository.findAll().stream()
                .filter(a -> a.getAnoNascimento() <= ano &&
                        (a.getAnoFalecimento() == 0 || a.getAnoFalecimento() >= ano))
                .toList();

        if (autores.isEmpty()) {
            System.out.println("Nenhum autor vivo no ano " + ano);
            return;
        }

        autores.forEach(System.out::println);
    }

    public void exibirEstatisticas() {
        long livrosPt = livroRepository.countByIdioma("pt");
        long livrosEn = livroRepository.countByIdioma("en");

        System.out.println("\n=== Estatísticas ===");
        System.out.println("Livros em português: " + livrosPt);
        System.out.println("Livros em inglês: " + livrosEn);
    }
}

