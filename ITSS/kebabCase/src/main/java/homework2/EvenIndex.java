package homework2;
import java.util.List;
public class EvenIndex {
    public EvenIndex() {
    }
    public int findEvenIndex(List<Integer> numbers, boolean findFirst) {

        if (numbers == null || numbers.isEmpty()) {
            throw new IllegalArgumentException("Input non valido"); // Input non valido
        }
        if (numbers.size() >= 2) {
            if (numbers.stream().allMatch(num -> num <= 0) || numbers.stream().allMatch(num -> num >= 0)) {
                throw new IllegalArgumentException("La lista deve contenere almeno un numero positivo e uno negativo");
            }
        }
        int index = -1;
        if (findFirst) {
            for (int i = 0; i < numbers.size(); i++) {
                int number = numbers.get(i);
                //Controlla se il numero corrente è pari
                if (number % 2 == 0) {
                    return i; //Ritorna l'indice appena trova il primo numero pari
                }
            }
        } else {
            for (int i = numbers.size() - 1; i >= 0; i--) {
                int number = numbers.get(i);
                //Controlla se il numero corrente è pari
                if (number % 2 == 0) {
                    return i; //Ritorna l'indice dell'ultimo numero pari trovato
                }
            }
        }
        return index;
    }
}
