package homework2;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.statistics.Histogram;
import net.jqwik.api.statistics.Statistics;
import net.jqwik.api.statistics.StatisticsReport;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class EvenIndexTest {
    EvenIndex evenIndex = new EvenIndex();

    // Test di input non validi
    @Property(generation = GenerationMode.RANDOMIZED)
    @Report(Reporting.GENERATED)
    @StatisticsReport(format = Histogram.class)
    void testInvalid(@ForAll("invalidLists") List<Integer> numbers,
                     @ForAll boolean findFirst) {
        assertThrows(IllegalArgumentException.class, () -> evenIndex.findEvenIndex(numbers, findFirst));
    }

    // Test di fallimento: lista contenente solo numeri dispari
    @Property(generation = GenerationMode.RANDOMIZED)
    @Report(Reporting.GENERATED)
    @StatisticsReport(format = Histogram.class)
    void testFail(@ForAll("oddsOnly") List<Integer> oddNumbers,
                  @ForAll boolean findFirst) {
        long positiveCount = oddNumbers.stream().filter(n -> n > 0).count();
        long negativeCount = oddNumbers.stream().filter(n -> n < 0).count();
        Statistics.label("Positivi").collect(positiveCount);
        Statistics.label("Negativi").collect(negativeCount);

        // Verifica che la lista contenga almeno un numero positivo e uno negativo
        boolean hasPositive = oddNumbers.stream().anyMatch(n -> n > 0);
        boolean hasNegative = oddNumbers.stream().anyMatch(n -> n < 0);
        assumeTrue(hasPositive && hasNegative, "La lista deve contenere sia numeri positivi che numeri negativi");

        // Verifica che la lista contenga solo numeri dispari
        assertTrue(oddNumbers.stream().allMatch(n -> n % 2 != 0));

        int expected = -1;
        int actual = evenIndex.findEvenIndex(oddNumbers, findFirst);
        assertEquals(expected, actual);
    }

    // Test di successo: lista contenente numeri misti (pari e dispari)
    @Property(generation = GenerationMode.RANDOMIZED)
    @Report(Reporting.GENERATED)
    @StatisticsReport(format = Histogram.class)
    void testPass(@ForAll @Size(min = 20, max = 50) List<@IntRange(min = -100, max = 100) Integer> originalNumbers,
                  @ForAll boolean findFirst) {
        // Verifica che la lista contenga sia numeri positivi che negativi
        boolean hasPositive = originalNumbers.stream().anyMatch(n -> n > 0);
        boolean hasNegative = originalNumbers.stream().anyMatch(n -> n < 0);
        assumeTrue(hasPositive && hasNegative, "La lista deve contenere almeno un numero positivo e uno negativo");

        // Statistiche sulla distribuzione pari/dispari
        originalNumbers.forEach(num -> Statistics.label(num % 2 == 0 ? "Pari" : "Dispari").collect(num));

        int expected = findFirst ? findFirstEven(originalNumbers) : findLastEven(originalNumbers);
        int actual = evenIndex.findEvenIndex(originalNumbers, findFirst);
        assertEquals(expected, actual);
    }

    // Generatore per test di input non validi
    @Provide
    Arbitrary<List<Integer>> invalidLists() {
        // Liste vuote, solo positivi e solo negativi
        return Arbitraries.oneOf(
                Arbitraries.just(List.of()), // Lista vuota
                Arbitraries.integers().greaterOrEqual(1).list().ofMinSize(2), // Solo positivi
                Arbitraries.integers().lessOrEqual(-1).list().ofMinSize(2) // Solo negativi
        );
    }

    // Generatore per test di fallimento (solo numeri dispari, sia positivi che negativi)
    @Provide
    Arbitrary<List<Integer>> oddsOnly() {
        return Arbitraries.integers().between(-99, 99)
                .filter(n -> n % 2 != 0) // Filtro per numeri dispari
                .list()
                .ofMinSize(2) // Almeno due elementi per garantire diversità
                .ofMaxSize(100)
                .filter(list -> {
                    boolean hasPositive = list.stream().anyMatch(n -> n > 0);
                    boolean hasNegative = list.stream().anyMatch(n -> n < 0);
                    return hasPositive && hasNegative; // Deve contenere sia positivi che negativi
                });
    }

    // Metodo ausiliario per trovare l'indice del primo numero pari
    private int findFirstEven(List<Integer> numbers) {
        for (int i = 0; i < numbers.size(); i++) {
            if (numbers.get(i) % 2 == 0) {
                return i;
            }
        }
        return -1;
    }

    // Metodo ausiliario per trovare l'indice dell'ultimo numero pari
    private int findLastEven(List<Integer> numbers) {
        for (int i = numbers.size() - 1; i >= 0; i--) {
            if (numbers.get(i) % 2 == 0) {
                return i;
            }
        }
        return -1;
    }
}
