import { useEffect, useState } from 'react';
import { getEstatisticas, getEstatisticasPeriodo, getRankingBairros } from '../services/api';
import type { Estatisticas, EstatisticasPeriodo, RankingBairro } from '../types';
import StatsWidget from '../components/StatsWidget';
import SlaWidget from '../components/SlaWidget';
import { BarChart2, MapPin } from 'lucide-react';

const tipoLabels: Record<string, string> = {
  BURACO: 'Buraco',
  LIXO: 'Lixo',
  VAZAMENTO: 'Vazamento',
  ILUMINACAO: 'Iluminação',
  ALAGAMENTO: 'Alagamento',
  ANIMAL: 'Animal',
};

const tipoEmoji: Record<string, string> = {
  BURACO: '🕳️',
  LIXO: '🗑️',
  VAZAMENTO: '💧',
  ILUMINACAO: '💡',
  ALAGAMENTO: '🌊',
  ANIMAL: '🐾',
};

const periodoOpcoes = [
  { label: '7 dias', value: 7 },
  { label: '30 dias', value: 30 },
  { label: '90 dias', value: 90 },
];

const Dashboard = () => {
  const [estatisticas, setEstatisticas] = useState<Estatisticas | null>(null);
  const [ranking, setRanking] = useState<RankingBairro[]>([]);
  const [periodo, setPeriodo] = useState<number>(30);
  const [estatisticasPeriodo, setEstatisticasPeriodo] = useState<EstatisticasPeriodo | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadingPeriodo, setLoadingPeriodo] = useState(false);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [statsRes, rankRes] = await Promise.all([
          getEstatisticas(),
          getRankingBairros(),
        ]);
        setEstatisticas(statsRes);
        setRanking(rankRes);
      } catch (error) {
        console.error('Erro ao buscar dados do dashboard', error);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  useEffect(() => {
    const fetchPeriodo = async () => {
      setLoadingPeriodo(true);
      try {
        const res = await getEstatisticasPeriodo(periodo);
        setEstatisticasPeriodo(res);
      } catch (error) {
        console.error('Erro ao buscar estatísticas por período', error);
        setEstatisticasPeriodo(null);
      } finally {
        setLoadingPeriodo(false);
      }
    };
    fetchPeriodo();
  }, [periodo]);

  if (loading) {
    return <div className="p-8 text-center text-[var(--color-my-on-surface-variant)] animate-pulse">Carregando dashboard...</div>;
  }

  const porTipo = estatisticas?.porTipo ?? {};
  const totalTipo = Object.values(porTipo).reduce((a, b) => a + b, 0) || 1;
  const tiposOrdenados = Object.entries(porTipo).sort((a, b) => b[1] - a[1]);

  return (
    <div className="fade-in max-w-6xl mx-auto space-y-8">
      <h2 className="text-3xl lg:text-4xl font-bold text-[var(--color-my-on-background)] tracking-tight">
        Dashboard
      </h2>

      {estatisticas && (
        <StatsWidget
          total={estatisticas.totalOcorrencias ?? estatisticas.total ?? 0}
          porStatus={estatisticas.porStatus}
        />
      )}

      <div className="bg-[var(--color-my-surface)] border border-[var(--color-my-surface-variant)] p-6 rounded-[28px] shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-4 mb-6">
          <h3 className="text-xl font-semibold text-[var(--color-my-on-surface)] flex items-center gap-2">
            <BarChart2 className="text-[var(--color-my-primary)]" />
            Ocorrências no Período
          </h3>
          <div className="flex gap-2">
            {periodoOpcoes.map((op) => (
              <button
                key={op.value}
                onClick={() => setPeriodo(op.value)}
                className={`px-4 py-1.5 rounded-full text-sm font-medium transition-colors border ${
                  periodo === op.value
                    ? 'bg-[var(--color-my-secondary-container)] text-[var(--color-my-on-secondary-container)] border-[var(--color-my-secondary-container)]'
                    : 'bg-[var(--color-my-surface)] text-[var(--color-my-on-surface-variant)] border-[var(--color-my-outline)] hover:bg-[#1C1B1F]/5'
                }`}
              >
                {op.label}
              </button>
            ))}
          </div>
        </div>

        {loadingPeriodo ? (
          <div className="h-16 rounded-2xl bg-[var(--color-my-background)] animate-pulse" />
        ) : estatisticasPeriodo ? (
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            <div className="p-4 rounded-2xl bg-[var(--color-my-background)] border border-[var(--color-my-surface-variant)]">
              <p className="text-xs text-[var(--color-my-on-surface-variant)] mb-1">Total</p>
              <p className="text-2xl font-bold text-[var(--color-my-on-surface)]">{estatisticasPeriodo.totalOcorrencias}</p>
            </div>
            <div className="p-4 rounded-2xl bg-[#F9DEDC] border border-[#F9DEDC]">
              <p className="text-xs text-[#410E0B] mb-1">Abertas</p>
              <p className="text-2xl font-bold text-[#410E0B]">{estatisticasPeriodo.porStatus['ABERTO'] || 0}</p>
            </div>
            <div className="p-4 rounded-2xl bg-[#FFD8E4] border border-[#FFD8E4]">
              <p className="text-xs text-[#31111D] mb-1">Em Análise</p>
              <p className="text-2xl font-bold text-[#31111D]">{estatisticasPeriodo.porStatus['EM_ANALISE'] || 0}</p>
            </div>
            <div className="p-4 rounded-2xl bg-[#B8F397] border border-[#B8F397]">
              <p className="text-xs text-[#042100] mb-1">Resolvidas</p>
              <p className="text-2xl font-bold text-[#042100]">{estatisticasPeriodo.porStatus['RESOLVIDO'] || 0}</p>
            </div>
          </div>
        ) : (
          <p className="text-[var(--color-my-on-surface-variant)] text-center py-4">Dados de período não disponíveis.</p>
        )}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {estatisticas && (
          <SlaWidget
            tempoMedioResolucaoDiasPorTipo={estatisticas.tempoMedioResolucaoDiasPorTipo || {}}
            criadasMesAtual={estatisticas.criadasMesAtual || 0}
            criadasMesPassado={estatisticas.criadasMesPassado || 0}
          />
        )}

        <div className="bg-[var(--color-my-surface)] border border-[var(--color-my-surface-variant)] p-6 rounded-[28px] shadow-sm">
          <h3 className="text-xl font-semibold mb-6 text-[var(--color-my-on-surface)] flex items-center gap-2">
            <MapPin className="text-[var(--color-my-primary)]" />
            Top Locais com Ocorrências
          </h3>
          <ul className="space-y-4">
            {ranking.map((item, index) => (
              <li key={index} className="flex items-center justify-between p-4 bg-[var(--color-my-background)] rounded-2xl hover:bg-[#1C1B1F]/5 transition-colors">
                <div className="flex items-center gap-4">
                  <div className="w-10 h-10 flex items-center justify-center rounded-full bg-[var(--color-my-secondary-container)] text-[var(--color-my-on-secondary-container)] font-bold shrink-0">
                    #{index + 1}
                  </div>
                  <span className="font-medium text-sm line-clamp-2">{item.enderecoAproximado}</span>
                </div>
                <span className="text-[var(--color-my-primary)] font-bold bg-[var(--color-my-primary-container)] px-4 py-1.5 rounded-full shrink-0 ml-2">
                  {item.total}
                </span>
              </li>
            ))}
            {ranking.length === 0 && (
              <li className="text-[var(--color-my-on-surface-variant)] text-center py-4">
                Nenhum dado de localização encontrado. Os registros precisam ter endereço ou coordenadas.
              </li>
            )}
          </ul>
        </div>
      </div>

      {tiposOrdenados.length > 0 && (
        <div className="bg-[var(--color-my-surface)] border border-[var(--color-my-surface-variant)] p-6 rounded-[28px] shadow-sm">
          <h3 className="text-xl font-semibold mb-6 text-[var(--color-my-on-surface)] flex items-center gap-2">
            <BarChart2 className="text-[var(--color-my-primary)]" />
            Ocorrências por Tipo
          </h3>
          <div className="space-y-4">
            {tiposOrdenados.map(([tipo, total]) => {
              const pct = Math.round((total / totalTipo) * 100);
              return (
                <div key={tipo} className="flex items-center gap-4">
                  <span className="text-xl w-8 shrink-0">{tipoEmoji[tipo] || '📌'}</span>
                  <div className="flex-1">
                    <div className="flex justify-between mb-1">
                      <span className="text-sm font-medium text-[var(--color-my-on-surface)]">{tipoLabels[tipo] || tipo}</span>
                      <span className="text-sm font-bold text-[var(--color-my-primary)]">{total} ({pct}%)</span>
                    </div>
                    <div className="w-full h-2.5 rounded-full bg-[var(--color-my-background)] border border-[var(--color-my-surface-variant)] overflow-hidden">
                      <div
                        className="h-full rounded-full bg-[var(--color-my-primary)] transition-all duration-500"
                        style={{ width: `${pct}%` }}
                      />
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
};

export default Dashboard;
