import { useEffect, useMemo, useState, useCallback } from 'react';
import { getOcorrencias, exportarCSV } from '../services/api';
import type { Ocorrencia } from '../types';
import OcorrenciaCard from '../components/OcorrenciaCard';
import OcorrenciaDetalheModal from '../components/OcorrenciaDetalheModal';
import { Download, RefreshCw, Search } from 'lucide-react';

const statusLabels: Record<string, string> = {
  ABERTO: 'Em Aberto',
  EM_ANALISE: 'Em Análise',
  RESOLVIDO: 'Resolvido',
};

const statusOptions = ['TODOS', 'ABERTO', 'EM_ANALISE', 'RESOLVIDO'] as const;

const formatProtocolo = (ocorrencia: Ocorrencia) => {
  if (ocorrencia.protocolo) {
    return ocorrencia.protocolo;
  }

  return `CIV-${String(ocorrencia.id).padStart(6, '0')}`;
};

const Ocorrencias = () => {
  const [ocorrencias, setOcorrencias] = useState<Ocorrencia[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState<(typeof statusOptions)[number]>('TODOS');
  const [selectedOcorrencia, setSelectedOcorrencia] = useState<Ocorrencia | null>(null);

  const fetchDados = async () => {
    setLoading(true);
    try {
      const data = await getOcorrencias();
      setOcorrencias(data.content || []);
    } catch (error) {
      console.error('Erro ao buscar ocorrências', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDados();
  }, []);

  const statusCount = useMemo(() => {
    return {
      TODOS: ocorrencias.length,
      ABERTO: ocorrencias.filter((ocorrencia) => ocorrencia.status === 'ABERTO').length,
      EM_ANALISE: ocorrencias.filter((ocorrencia) => ocorrencia.status === 'EM_ANALISE').length,
      RESOLVIDO: ocorrencias.filter((ocorrencia) => ocorrencia.status === 'RESOLVIDO').length,
    };
  }, [ocorrencias]);

  const filteredOcorrencias = useMemo(() => {
    const term = searchTerm.trim().toLowerCase();

    return ocorrencias.filter((ocorrencia) => {
      const statusMatch = statusFilter === 'TODOS' || ocorrencia.status === statusFilter;

      if (!statusMatch) {
        return false;
      }

      if (!term) {
        return true;
      }

      const searchableValues = [
        formatProtocolo(ocorrencia),
        ocorrencia.id,
        ocorrencia.descricao,
        ocorrencia.enderecoAproximado,
        ocorrencia.tipo,
        ocorrencia.plataforma,
      ];

      return searchableValues.some((value) => String(value).toLowerCase().includes(term));
    });
  }, [ocorrencias, searchTerm, statusFilter]);

  const handleExportCSV = useCallback(async () => {
    try {
      await exportarCSV(
        statusFilter !== 'TODOS' ? statusFilter : undefined,
      );
    } catch (error) {
      console.error('Erro ao exportar CSV', error);
    }
  }, [statusFilter]);

  return (
    <div className="fade-in max-w-7xl mx-auto">
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between mb-8 pb-4 border-b border-[var(--color-my-surface-variant)] gap-4">
        <div>
          <h2 className="text-3xl lg:text-4xl font-bold text-[var(--color-my-on-background)] tracking-tight">
            Ocorrências
          </h2>
          <p className="text-[var(--color-my-on-surface-variant)] mt-1">
            Gerencie e acompanhe os chamados abertos pelos cidadãos.
          </p>
        </div>

        <div className="flex items-center gap-2 flex-wrap">
          <button
            onClick={handleExportCSV}
            disabled={filteredOcorrencias.length === 0}
            className="flex items-center gap-2 px-4 py-2 rounded-full border border-[var(--color-my-outline)] text-[var(--color-my-on-surface)] hover:bg-[#1C1B1F]/5 transition-colors font-medium disabled:opacity-50"
          >
            <Download size={18} />
            Exportar CSV
          </button>

          <button
            onClick={fetchDados}
            disabled={loading}
            className="flex items-center gap-2 px-4 py-2 rounded-full border border-[var(--color-my-outline)] text-[var(--color-my-on-surface)] hover:bg-[#1C1B1F]/5 transition-colors font-medium disabled:opacity-50"
          >
            <RefreshCw size={18} className={loading ? 'animate-spin' : ''} />
            Atualizar
          </button>
        </div>
      </div>

      <section className="mb-7 space-y-4">
        <div className="relative">
          <Search size={18} className="absolute left-4 top-1/2 -translate-y-1/2 text-[var(--color-my-on-surface-variant)]" />
          <input
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
            placeholder="Buscar por protocolo, ID, descrição, endereço, tipo ou plataforma..."
            className="w-full pl-11 pr-4 py-3 rounded-2xl border border-[var(--color-my-outline)] bg-[var(--color-my-surface)] focus:outline-none focus:ring-2 focus:ring-[var(--color-my-primary)]/30"
          />
        </div>

        <div className="flex flex-wrap gap-2">
          {statusOptions.map((status) => (
            <button
              key={status}
              onClick={() => setStatusFilter(status)}
              className={`px-4 py-2 rounded-full border text-sm font-medium transition-colors ${
                statusFilter === status
                  ? 'bg-[var(--color-my-secondary-container)] text-[var(--color-my-on-secondary-container)] border-[var(--color-my-secondary-container)]'
                  : 'bg-[var(--color-my-surface)] text-[var(--color-my-on-surface-variant)] border-[var(--color-my-outline)] hover:bg-[#1C1B1F]/5'
              }`}
            >
              {status === 'TODOS' ? 'Todos' : statusLabels[status]} ({statusCount[status]})
            </button>
          ))}
        </div>
      </section>

      {loading && ocorrencias.length === 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6">
          {[...Array(6)].map((_, i) => (
            <div key={i} className="h-80 rounded-3xl bg-[var(--color-my-surface)] animate-pulse border border-[var(--color-my-surface-variant)]"></div>
          ))}
        </div>
      ) : filteredOcorrencias.length === 0 ? (
        <div className="text-center py-20 bg-[var(--color-my-surface)] rounded-3xl border border-[var(--color-my-surface-variant)]">
          <p className="text-xl text-[var(--color-my-on-surface-variant)]">Nenhuma ocorrência encontrada com os filtros atuais.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6">
          {filteredOcorrencias.map((ocorrencia) => (
            <OcorrenciaCard
              key={ocorrencia.id}
              ocorrencia={ocorrencia}
              onStatusChange={fetchDados}
              onOpenDetails={setSelectedOcorrencia}
            />
          ))}
        </div>
      )}

      {selectedOcorrencia && (
        <OcorrenciaDetalheModal
          ocorrencia={selectedOcorrencia}
          onClose={() => setSelectedOcorrencia(null)}
        />
      )}
    </div>
  );
};

export default Ocorrencias;
