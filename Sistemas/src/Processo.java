public class Processo {

    private int pid;
    private int tempoTotalNecessario;
    private int tp;
    private int cp;
    private EstadoProcesso estado;
    private int nes;
    private int nCpu;

    public Processo(int pid, int tempoTotalNecessario) {
        this.pid = pid;
        this.tempoTotalNecessario = tempoTotalNecessario;
        this.tp = 0;
        this.cp = 1;
        this.estado = EstadoProcesso.PRONTO;
        this.nes = 0;
        this.nCpu = 0;
    }


    @Override
    public String toString() {
        return String.format(
                "PID: %d | Estado: %s | TP: %d/%d | CP: %d | Usos CPU: %d | Operações E/S: %d",
                pid,
                estado,
                tp,
                tempoTotalNecessario,
                cp,
                nCpu,
                nes
        );
    }

    public int getPid() {
        return pid; }
    public int getTp() {
        return tp; }
    public int getTempoTotalNecessario() {
        return tempoTotalNecessario; }
    public EstadoProcesso getEstado() {
        return estado; }

    public void setEstado(EstadoProcesso estado) {
        this.estado = estado; }
    public void setCp(int cp) {
        this.cp = cp; }
    public void setTp(int tp) {
        this.tp = tp; }

    public void incrementaNCpu() {
        this.nCpu++; }
    public void incrementaNes() {
        this.nes++; }
}