import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.*;

class PrimeTask implements Callable<PrimeResult> {
    private int start;
    private int end;

    public PrimeTask(int start, int end) {
        this.start = start;
        this.end = end;
    }

    public boolean isPrime(int num) {

            if (num <= 1)
                return false;

            if (num == 2 || num == 3)
                return true;

            if (num % 2 == 0 || num % 3 == 0)
                return false;

            for (int i = 5; i*i<=num; i = i + 6)
                if (num % i == 0 || num % (i + 2) == 0)
                    return false;

            return true;
        }
    @Override
    public PrimeResult call() {
        long sum = 0;
        long numberOfPrimes = 0;
        ArrayList<Integer> lastTenNumbers = new ArrayList<>();
        if (end > 2 && start <= 2) {
            sum += 2;
            numberOfPrimes++;
            if (lastTenNumbers.size() < 10) {
                lastTenNumbers.add(2);
            }
        }
        for(int i = end-1; i > start; i-=2) {
            if(isPrime(i)) {
                numberOfPrimes++;
                sum += i;
                if(numberOfPrimes <= 10)
                    lastTenNumbers.add(i);
            }


        }

        return new PrimeResult(sum, numberOfPrimes, lastTenNumbers);
    }
}

class PrimeResult {
    private long sum;
    private long numberOfPrimes;
    ArrayList<Integer> lastTenNumbers;

    public PrimeResult(long sum, long numberOfPrimes, ArrayList<Integer> lastTenNumbers) {
        this.sum = sum;
        this.numberOfPrimes = numberOfPrimes;
        this.lastTenNumbers = lastTenNumbers;
    }

    public long getSum() {
        return this.sum;
    }

    public long getNumberOfPrimes() {
        return this.numberOfPrimes;
    }

    public ArrayList<Integer> getLastTenNumbers() {
        return this.lastTenNumbers;
    }
}

public class Main {
    public static void main(String[] args) throws IOException {
        ArrayList<Future<PrimeResult>> futureList = new ArrayList<>();
        long totalSum = 0;
        long totalPrimes = 0;
        ArrayList<Integer> lastTenNumbers = new ArrayList<>();
        ExecutorService taskExec = Executors.newFixedThreadPool(8);

        long startTime = System.nanoTime();
        for(int i = 0; i < 8; i++) {
            PrimeTask task = new PrimeTask((int)(Math.pow(10,i)), (int)(Math.pow(10,i+1)));
            futureList.add(taskExec.submit(task));
        }

        taskExec.shutdown();

        try {
            if(!taskExec.awaitTermination(1, TimeUnit.SECONDS)) {
                taskExec.shutdownNow();
            }

            for(int i = 0; i < futureList.size(); i++) {
                PrimeResult result = futureList.get(i).get();
                totalSum += result.getSum();
                totalPrimes += result.getNumberOfPrimes();
                if(i == futureList.size()-1)
                    lastTenNumbers.addAll(result.getLastTenNumbers());

            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            taskExec.shutdownNow();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        long endTime = System.nanoTime();
        long duration = (endTime - startTime) / 1_000_000;

        Collections.sort(lastTenNumbers);
        BufferedWriter writer = new BufferedWriter(new FileWriter("primes.txt"));
        writer.write("multithreaded approach: ");
        writer.write(Long.toString(duration) + "ms ");
        writer.write(Long.toString(totalPrimes) + " ");
        writer.write(Long.toString(totalSum) + " ");
        writer.write(String.valueOf(lastTenNumbers));
        writer.close();
    }
}