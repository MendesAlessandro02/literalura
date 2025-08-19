package com.alura.litealura.view;

import com.alura.litealura.services.LivroService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class Principal implements CommandLineRunner {

    private final Scanner scanner = new Scanner(System.in);
    private final LivroService livroService;

    public Principal(LivroService livroService) {
        this.livroService = livroService;
    }

    @Override
    public void run(String... args) {
        int opcao = -1;

        while (opcao != 0) {
            exibirMenu();

            try {
                opcao = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número.");
                continue;
            }

            switch (opcao) {
                case 1 -> {
                    System.out.print("Digite o título do livro: ");
                    String titulo = scanner.nextLine();
                    livroService.buscarLivroPorTitulo(titulo);
                }
                case 2 -> livroService.listarTodosOsLivros();
                case 3 -> {
                    System.out.print("Digite o idioma (ex: en ou pt): ");
                    String idioma = scanner.nextLine();
                    livroService.listarLivrosPorIdioma(idioma);
                }
                case 4 -> livroService.listarAutores();
                case 5 -> {
                    System.out.print("Digite o ano para consulta: ");
                    try {
                        int ano = Integer.parseInt(scanner.nextLine());
                        livroService.listarAutoresVivosEmAno(ano);
                    } catch (NumberFormatException e) {
                        System.out.println("Ano inválido.");
                    }
                }
                case 6 -> livroService.exibirEstatisticas();
                case 0 -> System.out.println("Saindo... Até mais!");
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void exibirMenu() {
        System.out.println("""
                
                \n========= MENU LITERAlura =========
                1 - Buscar livro por título
                2 - Listar todos os livros
                3 - Listar livros por idioma
                4 - Listar autores
                5 - Listar autores vivos em determinado ano
                6 - Exibir estatísticas por idioma
                0 - Sair
                ==================================
                """);
        System.out.print("Escolha uma opção: ");
    }
}
