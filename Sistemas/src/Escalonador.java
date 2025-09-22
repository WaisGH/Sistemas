import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Escalonador {
    private static final int QUANTUM = 1000;
    private static final double CHANCE_IO = 0.01;
    private static final double CHANCE_SAIR_BLOQUEADO = 0.30;
    private static final int TOTAL_PROCESSOS = 10;
    private static final Map<Integer, Integer> TEMPOS_EXECUCAO = Map.ofEntries(
            Map.entry(0, 10000), Map.entry(1, 5000), Map.entry(2, 7000),
            Map.entry(3, 3000), Map.entry(4, 3000), Map.entry(5, 8000),
            Map.entry(6, 2000), Map.entry(7, 5000), Map.entry(8, 4000),
            Map.entry(9, 10000)
    );

    private List<Processo> processos;
    private Random random;
    private final String ARQUIVO_TABELA = "tabela_de_processos.txt";

    public Escalonador() {
        processos = new ArrayList<>();
        random = new Random();

        for (int i = 0; i < TOTAL_PROCESSOS; i++) {
            processos.add(new Processo(i, TEMPOS_EXECUCAO.get(i)));
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(ARQUIVO_TABELA, false))) {
            writer.println("--- Tabela de Processos Inicial ---");
            gravarTabela(writer);
        } catch (IOException e) {
            System.err.println("Erro ao inicializar o arquivo da tabela de processos: " + e.getMessage());
        }
    }

    private boolean todosTerminados() {
        for (Processo p : processos) {
            if (p.getEstado() != EstadoProcesso.TERMINADO) {
                return false;
            }
        }
        return true;
    }

    private void gravarTabela(PrintWriter writer) {
        for (Processo p : processos) {
            writer.println(p.toString());
        }
        writer.println();
    }

    private void atualizarArquivoTabela(String titulo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ARQUIVO_TABELA, true))) {
            writer.println("--- " + titulo + " ---");
            gravarTabela(writer);
        } catch (IOException e) {
            System.err.println("Erro ao gravar no arquivo da tabela de processos: " + e.getMessage());
        }
    }

    public void simular() {
        System.out.println(">>> INICIANDO SIMULAÇÃO DE ESCALONAMENTO DE PROCESSOS <<<\n");

        while (!todosTerminados()) {
            for (Processo processo : processos) {
                switch (processo.getEstado()) {
                    case PRONTO:
                        processo.setEstado(EstadoProcesso.EXECUTANDO);
                        processo.incrementaNCpu();

                        boolean ocorreuIo = false;
                        for (int i = 0; i < QUANTUM; i++) {
                            if (processo.getTp() >= processo.getTempoTotalNecessario()) {
                                break;
                            }

                            processo.setTp(processo.getTp() + 1);
                            processo.setCp(processo.getTp() + 1);

                            if (random.nextDouble() < CHANCE_IO) {
                                processo.incrementaNes();
                                processo.setEstado(EstadoProcesso.BLOQUEADO);
                                ocorreuIo = true;
                                System.out.printf("\n[TROCA DE CONTEXTO] Processo %d: EXECUTANDO >>> BLOQUEADO\n", processo.getPid());
                                System.out.println(processo);
                                atualizarArquivoTabela(String.format("Contexto PID %d -> BLOQUEADO", processo.getPid()));
                                break;
                            }
                        }

                        if (processo.getEstado() == EstadoProcesso.EXECUTANDO) {
                            if (processo.getTp() >= processo.getTempoTotalNecessario()) {
                                processo.setEstado(EstadoProcesso.TERMINADO);
                                System.out.println("\n----------------------------------------------------");
                                System.out.printf("[PROCESSO FINALIZADO] PID: %d\n", processo.getPid());
                                System.out.println(processo);
                                System.out.println("----------------------------------------------------\n");
                                atualizarArquivoTabela(String.format("Processo PID %d -> TERMINADO", processo.getPid()));
                            } else {
                                processo.setEstado(EstadoProcesso.PRONTO);
                                System.out.printf("\n[TROCA DE CONTEXTO] Processo %d: EXECUTANDO >>> PRONTO (Fim do Quantum)\n", processo.getPid());
                                System.out.println(processo);
                                atualizarArquivoTabela(String.format("Contexto PID %d -> PRONTO", processo.getPid()));
                            }
                        }
                        break;

                    case BLOQUEADO:
                        if (random.nextDouble() < CHANCE_SAIR_BLOQUEADO) {
                            processo.setEstado(EstadoProcesso.PRONTO);
                            System.out.printf("\n[INFO] Processo %d saiu do estado BLOQUEADO para PRONTO.\n", processo.getPid());
                            atualizarArquivoTabela(String.format("Processo PID %d saiu de BLOQUEADO", processo.getPid()));
                        }
                        break;

                    case EXECUTANDO:
                    case TERMINADO:

                        break;
                }
            }
        }
        System.out.println(">>> SIMULAÇÃO FINALIZADA: Todos os processos foram concluídos. <<<");
        System.out.printf("O estado final de todos os processos foi salvo em '%s'\n", ARQUIVO_TABELA);
    }
}