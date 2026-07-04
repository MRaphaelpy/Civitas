import { useEffect, useMemo, useState } from 'react';
import { format } from 'date-fns';
import { ptBR } from 'date-fns/locale';
import { Clock3, X, ZoomIn } from 'lucide-react';
import { getOcorrenciaTimeline, getImagemUrl } from '../services/api';
import type { Ocorrencia, TimelineEvento } from '../types';

interface Props {
  ocorrencia: Ocorrencia;
  onClose: () => void;
}

const statusLabels: Record<string, string> = {
  ABERTO: 'Em Aberto',
  EM_ANALISE: 'Em Análise',
  RESOLVIDO: 'Resolvido',
};

const formatProtocolo = (ocorrencia: Ocorrencia) => {
  if (ocorrencia.protocolo) {
    return ocorrencia.protocolo;
  }

  return `CIV-${String(ocorrencia.id).padStart(6, '0')}`;
};

const buildFallbackTimeline = (ocorrencia: Ocorrencia): TimelineEvento[] => {
  const eventos: TimelineEvento[] = [
    {
      id: `criado-${ocorrencia.id}`,
      status: 'ABERTO',
      descricao: 'Ocorrência criada pelo cidadão.',
      data: ocorrencia.dataCriacao,
      autor: `Cidadão via ${ocorrencia.plataforma}`,
      responsavelNome: `Cidadão via ${ocorrencia.plataforma}`,
      provaTexto: 'Registro inicial da ocorrência no sistema.',
    },
  ];

  if (ocorrencia.dataAtualizacao !== ocorrencia.dataCriacao) {
    eventos.push({
      id: `atualizado-${ocorrencia.id}`,
      status: ocorrencia.status,
      descricao: `Status atualizado para ${statusLabels[ocorrencia.status] || ocorrencia.status}.`,
      data: ocorrencia.dataAtualizacao,
      autor: 'Equipe Civitas',
      responsavelNome: 'Equipe Civitas',
      provaTexto: 'Atualização administrativa de status.',
    });
  }

  return eventos;
};

const normalizeTimeline = (eventos: TimelineEvento[]): TimelineEvento[] => {
  return eventos
    .filter((evento) => Boolean(evento.data))
    .sort((a, b) => new Date(a.data).getTime() - new Date(b.data).getTime());
};

const OcorrenciaDetalheModal = ({ ocorrencia, onClose }: Props) => {
  const [timeline, setTimeline] = useState<TimelineEvento[]>([]);
  const [loadingTimeline, setLoadingTimeline] = useState(true);
  const [zoomImageOpen, setZoomImageOpen] = useState(false);

  useEffect(() => {
    const fetchTimeline = async () => {
      setLoadingTimeline(true);
      try {
        const eventos = await getOcorrenciaTimeline(ocorrencia.id);
        setTimeline(normalizeTimeline(eventos));
      } catch (error) {
        console.error('Erro ao carregar timeline da ocorrência', error);
        setTimeline(buildFallbackTimeline(ocorrencia));
      } finally {
        setLoadingTimeline(false);
      }
    };

    fetchTimeline();
  }, [ocorrencia]);

  useEffect(() => {
    const onEscape = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        if (zoomImageOpen) {
          setZoomImageOpen(false);
          return;
        }
        onClose();
      }
    };

    document.addEventListener('keydown', onEscape);
    return () => {
      document.removeEventListener('keydown', onEscape);
    };
  }, [onClose, zoomImageOpen]);

  const imagemCompleta = useMemo(() => getImagemUrl(ocorrencia.imagemUrl), [ocorrencia.imagemUrl]);

  return (
    <>
      <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm" onClick={onClose} />

      <section className="fixed inset-0 z-[60] p-4 md:p-10 overflow-y-auto" role="dialog" aria-modal="true">
        <div className="max-w-6xl mx-auto bg-[var(--color-my-surface)] rounded-3xl border border-[var(--color-my-surface-variant)] shadow-xl">
          <header className="px-6 md:px-8 py-5 border-b border-[var(--color-my-surface-variant)] flex items-start justify-between gap-4 sticky top-0 bg-[var(--color-my-surface)] rounded-t-3xl z-10">
            <div>
              <p className="text-sm text-[var(--color-my-on-surface-variant)]">Protocolo {formatProtocolo(ocorrencia)}</p>
              <h3 className="text-2xl font-semibold text-[var(--color-my-on-surface)] mt-1">{ocorrencia.descricao}</h3>
              {ocorrencia.enderecoAproximado && (
                <p className="text-sm text-[var(--color-my-on-surface-variant)] mt-2">
                  {ocorrencia.enderecoAproximado}
                </p>
              )}
            </div>

            <button
              onClick={onClose}
              className="p-2 rounded-full border border-[var(--color-my-outline)] hover:bg-black/5 transition-colors"
              aria-label="Fechar detalhes"
            >
              <X size={20} />
            </button>
          </header>

          <div className="grid grid-cols-1 xl:grid-cols-[1.3fr_1fr] gap-8 p-6 md:p-8">
            <div>
              <h4 className="text-lg font-semibold mb-4 flex items-center gap-2 text-[var(--color-my-on-surface)]">
                <Clock3 size={20} />
                Linha do Tempo Histórica
              </h4>

              {loadingTimeline ? (
                <div className="space-y-4">
                  {[...Array(4)].map((_, index) => (
                    <div
                      key={index}
                      className="h-16 rounded-2xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-background)] animate-pulse"
                    />
                  ))}
                </div>
              ) : timeline.length === 0 ? (
                <div className="p-5 rounded-2xl border border-[var(--color-my-surface-variant)] text-[var(--color-my-on-surface-variant)]">
                  Nenhum evento histórico encontrado para esta ocorrência.
                </div>
              ) : (
                <ol className="space-y-4">
                  {timeline.map((evento, index) => (
                    <li
                      key={`${evento.id || index}-${evento.data}`}
                      className="relative pl-7 pr-4 py-4 rounded-2xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-background)]"
                    >
                      <span className="absolute left-3 top-6 w-2.5 h-2.5 rounded-full bg-[var(--color-my-primary)]" />
                      <p className="text-xs text-[var(--color-my-on-surface-variant)]">
                        {format(new Date(evento.data), "dd 'de' MMM yyyy 'às' HH:mm", { locale: ptBR })}
                      </p>
                      <p className="font-semibold text-[var(--color-my-on-surface)] mt-1">{evento.descricao}</p>
                      <p className="text-sm text-[var(--color-my-on-surface-variant)] mt-1">
                        Status: {statusLabels[evento.status] || evento.status}
                      </p>
                      {evento.responsavelNome && (
                        <p className="text-sm text-[var(--color-my-on-surface-variant)] mt-1">
                          Responsável: {evento.responsavelNome}
                        </p>
                      )}
                      {evento.provaTexto && (
                        <p className="text-sm text-[var(--color-my-on-surface-variant)] mt-1">
                          Prova textual: {evento.provaTexto}
                        </p>
                      )}
                      {evento.provaImagemUrl && (
                        <a
                          href={evento.provaImagemUrl}
                          target="_blank"
                          rel="noreferrer"
                          className="inline-flex mt-2 text-sm font-medium text-[var(--color-my-primary)] hover:underline"
                        >
                          Ver foto de comprovação
                        </a>
                      )}
                      {evento.observacao && (
                        <p className="text-sm text-[var(--color-my-on-surface-variant)] mt-1">Observação: {evento.observacao}</p>
                      )}
                    </li>
                  ))}
                </ol>
              )}
            </div>

            <div className="space-y-4">
              <div className="p-5 rounded-2xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-background)]">
                <p className="text-sm text-[var(--color-my-on-surface-variant)]">Status Atual</p>
                <p className="text-xl font-semibold text-[var(--color-my-on-surface)] mt-1">
                  {statusLabels[ocorrencia.status] || ocorrencia.status}
                </p>
                <p className="text-sm text-[var(--color-my-on-surface-variant)] mt-3">
                  Plataforma: {ocorrencia.plataforma}
                </p>
              </div>

              <div className="p-5 rounded-2xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-background)]">
                <h5 className="font-semibold text-[var(--color-my-on-surface)] mb-3">Evidência</h5>

                {imagemCompleta ? (
                  <button
                    onClick={() => setZoomImageOpen(true)}
                    className="w-full rounded-2xl overflow-hidden border border-[var(--color-my-surface-variant)] group relative"
                  >
                    <img
                      src={imagemCompleta}
                      alt="Imagem de evidência"
                      className="w-full h-56 object-cover group-hover:scale-105 transition-transform duration-500"
                    />
                    <span className="absolute bottom-3 right-3 inline-flex items-center gap-2 px-3 py-1.5 rounded-full text-xs font-medium bg-black/70 text-white">
                      <ZoomIn size={14} />
                      Ampliar
                    </span>
                  </button>
                ) : (
                  <p className="text-sm text-[var(--color-my-on-surface-variant)]">Sem imagem anexada para esta ocorrência.</p>
                )}
              </div>
            </div>
          </div>
        </div>
      </section>

      {zoomImageOpen && imagemCompleta && (
        <div className="fixed inset-0 z-[70] bg-black/85 p-4 flex items-center justify-center" onClick={() => setZoomImageOpen(false)}>
          <img
            src={imagemCompleta}
            alt="Imagem de evidência ampliada"
            className="max-h-[92vh] max-w-[96vw] object-contain rounded-2xl border border-white/20"
          />
        </div>
      )}
    </>
  );
};

export default OcorrenciaDetalheModal;
