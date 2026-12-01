package br.edu.ufersa.cinerex.features.filme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Popula o catálogo inicial de filmes quando o banco está vazio.
 *
 * O front exibe um catálogo inicial fixo (FILMES_INICIAIS) enquanto a API
 * retorna uma lista vazia. Sem essa carga, editar/excluir um desses itens
 * falharia com 404, pois os IDs exibidos não existiriam no banco.
 */
@Component
class FilmeInicialInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(FilmeInicialInitializer.class);

    private final FilmeRepository repository;

    FilmeInicialInitializer(FilmeRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.save(new Filme(
                "Devoradores de Estrelas", Classificacao.DOZE, 2026, "Denis Villeneuve",
                new BigDecimal("25.00"), 140,
                "Uma equipe de astronautas parte em uma missão para salvar a Terra.",
                "Ficção Científica", "Warner Bros", null));
        repository.save(new Filme(
                "Obsessão", Classificacao.DEZESSEIS, 2025, "Ari Aster",
                new BigDecimal("22.00"), 110,
                "Um thriller psicológico sobre uma obsessão que foge ao controle.",
                "Suspense", "A24", null));
        repository.save(new Filme(
                "Cinco Noites no Freddy 2", Classificacao.CATORZE, 2025, "Emma Tammi",
                new BigDecimal("20.00"), 115,
                "A continuação do terror que assombra as noites de uma cidade.",
                "Terror", "Universal", null));
        repository.save(new Filme(
                "Homem Aranha: Um novo dia", Classificacao.DOZE, 2026, "Jon Watts",
                new BigDecimal("28.00"), 135,
                "O herói aracnídeo enfrenta um novo desafio em Nova York.",
                "Ação", "Sony Pictures", null));
        repository.save(new Filme(
                "Extermínio: A evolução", Classificacao.DEZOITO, 2025, "Danny Boyle",
                new BigDecimal("24.00"), 125,
                "Humanos tentam sobreviver a uma nova evolução da praga.",
                "Ação", "Columbia Pictures", null));

        log.info("Catálogo inicial de filmes criado ({} filmes).", repository.count());
    }
}
