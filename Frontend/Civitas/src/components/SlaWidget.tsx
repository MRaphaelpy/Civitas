import { ArrowDownRight, ArrowRight, ArrowUpRight, Timer } from 'lucide-react';

interface SlaWidgetProps {
  tempoMedioResolucaoDiasPorTipo: Record<string, number>;
  criadasMesAtual: number;
  criadasMesPassado: number;
}

const formatTipo = (tipo: string) => tipo.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, (l) => l.toUpperCase());

const SlaWidget = ({
  tempoMedioResolucaoDiasPorTipo,
  criadasMesAtual,
  criadasMesPassado,
}: SlaWidgetProps) => {
  const linhas = Object.entries(tempoMedioResolucaoDiasPorTipo)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 8);

  const variacaoAbsoluta = criadasMesAtual - criadasMesPassado;
  const variacaoPercentual = criadasMesPassado > 0
    ? (variacaoAbsoluta / criadasMesPassado) * 100
    : (criadasMesAtual > 0 ? 100 : 0);

  const tendenciaSubiu = variacaoAbsoluta > 0;
  const tendenciaCaiu = variacaoAbsoluta < 0;

  return (
    <div className="bg-[var(--color-my-surface)] border border-[var(--color-my-surface-variant)] p-6 rounded-[28px] shadow-sm space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h3 className="text-xl font-semibold text-[var(--color-my-on-surface)] flex items-center gap-2">
            <Timer className="text-[var(--color-my-primary)]" />
            SLA e Tendencia
          </h3>
          <p className="text-sm text-[var(--color-my-on-surface-variant)] mt-1">
            Tempo medio para concluir ocorrencias por tipo
          </p>
        </div>

        <div className="rounded-2xl px-4 py-3 bg-[var(--color-my-background)] border border-[var(--color-my-surface-variant)] min-w-[230px]">
          <p className="text-xs uppercase tracking-wide text-[var(--color-my-on-surface-variant)] mb-2">Tendencia de abertura</p>
          <div className="flex items-center gap-2">
            {tendenciaSubiu && <ArrowUpRight className="text-[#B3261E]" size={18} />}
            {tendenciaCaiu && <ArrowDownRight className="text-[#386A20]" size={18} />}
            {!tendenciaSubiu && !tendenciaCaiu && <ArrowRight className="text-[var(--color-my-on-surface-variant)]" size={18} />}

            <span
              className={`text-lg font-bold ${
                tendenciaSubiu ? 'text-[#B3261E]' : tendenciaCaiu ? 'text-[#386A20]' : 'text-[var(--color-my-on-surface)]'
              }`}
            >
              {variacaoPercentual >= 0 ? '+' : ''}{variacaoPercentual.toFixed(1)}%
            </span>
          </div>
          <p className="text-xs text-[var(--color-my-on-surface-variant)] mt-1">
            Mes atual: <strong>{criadasMesAtual}</strong> | Mes passado: <strong>{criadasMesPassado}</strong>
          </p>
        </div>
      </div>

      <div className="space-y-3">
        {linhas.map(([tipo, media]) => (
          <div
            key={tipo}
            className="flex items-center justify-between rounded-2xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-background)] px-4 py-3"
          >
            <span className="font-medium text-[var(--color-my-on-surface)]">{formatTipo(tipo)}</span>
            <span className="font-bold text-[var(--color-my-primary)]">{media.toFixed(2)} dias</span>
          </div>
        ))}

        {linhas.length === 0 && (
          <div className="rounded-2xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-background)] px-4 py-8 text-center text-[var(--color-my-on-surface-variant)]">
            Ainda nao ha ocorrencias resolvidas suficientes para calcular o SLA.
          </div>
        )}
      </div>
    </div>
  );
};

export default SlaWidget;
