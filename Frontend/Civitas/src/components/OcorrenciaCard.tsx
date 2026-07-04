import { format } from 'date-fns';
import { ptBR } from 'date-fns/locale';
import type { Ocorrencia } from '../types';
import { Clock, MapPin, AlertCircle, History, Image as ImageIcon, Trash2 } from 'lucide-react';
import { useState } from 'react';
import { atualizarStatus, cancelarOcorrencia, getOcorrenciaTimeline, getImagemUrl } from '../services/api';
import type { TimelineEvento } from '../types';

interface Props {
  ocorrencia: Ocorrencia;
  onStatusChange: () => void;
  onOpenDetails: (ocorrencia: Ocorrencia) => void;
}

const statusConfig: Record<string, { label: string, color: string, nextAction?: string }> = {
  ABERTO: { label: 'Em Aberto', color: 'bg-red-100 text-red-800 border-red-200', nextAction: 'EM_ANALISE' },
  EM_ANALISE: { label: 'Em Análise', color: 'bg-yellow-100 text-yellow-800 border-yellow-200', nextAction: 'RESOLVIDO' },
  RESOLVIDO: { label: 'Resolvido', color: 'bg-green-100 text-green-800 border-green-200' },
  CANCELADO: { label: 'Cancelado', color: 'bg-gray-100 text-gray-600 border-gray-200' },
};

const formatProtocolo = (ocorrencia: Ocorrencia) => {
  if (ocorrencia.protocolo) {
    return ocorrencia.protocolo;
  }

  return `CIV-${String(ocorrencia.id).padStart(6, '0')}`;
};

const OcorrenciaCard = ({ ocorrencia, onStatusChange, onOpenDetails }: Props) => {
  const [loading, setLoading] = useState(false);
  const [statusModalOpen, setStatusModalOpen] = useState(false);
  const [responsavelNome, setResponsavelNome] = useState('');
  const [provaTexto, setProvaTexto] = useState('');
  const [provaImagemUrl, setProvaImagemUrl] = useState('');
  const [imagensSelecionadas, setImagensSelecionadas] = useState<File[]>([]);

  const [auditoriaModalOpen, setAuditoriaModalOpen] = useState(false);
  const [timeline, setTimeline] = useState<TimelineEvento[]>([]);
  const [loadingAuditoria, setLoadingAuditoria] = useState(false);
  const [imagemAmpliada, setImagemAmpliada] = useState<string | null>(null);

  const [cancelarModalOpen, setCancelarModalOpen] = useState(false);
  const [canceladoPor, setCanceladoPor] = useState('');
  const [motivoCancelamento, setMotivoCancelamento] = useState('');
  const [loadingCancelar, setLoadingCancelar] = useState(false);

  const config = statusConfig[ocorrencia.status] || { label: ocorrencia.status, color: 'bg-gray-100 text-gray-800' };

  const handleCancelar = async () => {
    if (!canceladoPor.trim() || !motivoCancelamento.trim()) {
      alert('Preencha o responsável e o motivo antes de cancelar.');
      return;
    }
    setLoadingCancelar(true);
    try {
      await cancelarOcorrencia(ocorrencia.id, canceladoPor.trim(), motivoCancelamento.trim());
      onStatusChange();
      setCancelarModalOpen(false);
      setCanceladoPor('');
      setMotivoCancelamento('');
    } catch (error) {
      console.error('Erro ao cancelar ocorrência', error);
      alert('Falha ao cancelar a ocorrência.');
    } finally {
      setLoadingCancelar(false);
    }
  };

  const resetStatusForm = () => {
    setResponsavelNome('');
    setProvaTexto('');
    setProvaImagemUrl('');
    setImagensSelecionadas([]);
  };

  const handleStatusUpdate = async () => {
    const currentConfig = statusConfig[ocorrencia.status];
    const nome = responsavelNome.trim();
    const prova = provaTexto.trim();
    const imagem = provaImagemUrl.trim();

    if (!currentConfig?.nextAction) return;
    if (!nome || !prova) {
      alert('Preencha o responsável e a prova em texto antes de avançar.');
      return;
    }

    setLoading(true);
    try {
      await atualizarStatus(ocorrencia.id, {
        status: currentConfig.nextAction,
        responsavelNome: nome,
        provaTexto: prova,
        provaImagemUrl: imagem || undefined,
        imagens: imagensSelecionadas,
      });
      onStatusChange();
      setStatusModalOpen(false);
      resetStatusForm();
    } catch (error) {
      console.error("Erro ao atualizar status", error);
      alert("Falha ao atualizar o status.");
    } finally {
      setLoading(false);
    }
  };

  const handleOpenAuditoria = async (event: React.MouseEvent) => {
    event.stopPropagation();
    setAuditoriaModalOpen(true);
    setLoadingAuditoria(true);
    try {
      const data = await getOcorrenciaTimeline(ocorrencia.id);
      
      const eventoAberto: TimelineEvento = {
        id: `aberto-${ocorrencia.id}`,
        status: 'ABERTO',
        descricao: ocorrencia.descricao,
        data: ocorrencia.dataCriacao,
        autor: `Cidadão via ${ocorrencia.plataforma}`,
      };
      
      setTimeline([...data, eventoAberto]);
    } catch (error) {
      console.error("Erro ao carregar auditoria", error);
    } finally {
      setLoadingAuditoria(false);
    }
  };

  return (
    <div
      role="button"
      tabIndex={0}
      onClick={() => onOpenDetails(ocorrencia)}
      onKeyDown={(event) => {
        if (event.key === 'Enter' || event.key === ' ') {
          event.preventDefault();
          onOpenDetails(ocorrencia);
        }
      }}
      className="text-left bg-[var(--color-my-surface)] border border-[var(--color-my-surface-variant)] rounded-3xl p-6 shadow-sm hover:shadow-md transition-shadow flex flex-col h-full relative overflow-hidden group"
    >
      {ocorrencia.imagemUrl && (
        <div className="w-full h-48 -mt-6 -mx-6 mb-6 overflow-hidden rounded-t-3xl bg-gray-200 relative">
          <img
            src={getImagemUrl(ocorrencia.imagemUrl) ?? undefined}
            alt="Anexo da ocorrência"
            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
            onError={(e) => {
              (e.target as HTMLImageElement).style.display = 'none';
            }}
          />
        </div>
      )}

      <div className="flex justify-between items-start mb-4">
        <div>
          <p className="text-xs font-medium text-[var(--color-my-primary)] mb-2">Protocolo {formatProtocolo(ocorrencia)}</p>
          <span className={`inline-flex items-center px-3 py-1 rounded-full text-sm font-medium border ${config.color} mb-2`}>
            {config.label}
          </span>
          <h3 className="text-xl font-semibold text-[var(--color-my-on-surface)] line-clamp-2">
            {ocorrencia.descricao}
          </h3>
        </div>
      </div>

      <div className="space-y-3 mb-6 flex-1 text-[var(--color-my-on-surface-variant)]">
        <div className="flex items-start gap-2">
          <MapPin size={18} className="mt-0.5 shrink-0" />
          <span className="text-sm">
            {ocorrencia.enderecoAproximado || `${ocorrencia.latitude?.toFixed(5)}, ${ocorrencia.longitude?.toFixed(5)}`}
          </span>
        </div>
        <div className="flex items-center gap-2">
          <Clock size={18} className="shrink-0" />
          <span className="text-sm">
            {format(new Date(ocorrencia.dataCriacao), "dd 'de' MMM, yyyy 'às' HH:mm", { locale: ptBR })}
          </span>
        </div>
        <div className="flex items-center gap-2">
          <AlertCircle size={18} className="shrink-0" />
          <span className="text-sm font-medium">Tipo: {ocorrencia.tipo.replace('_', ' ')}</span>
        </div>
      </div>


      <div className="pt-4 border-t border-[var(--color-my-surface-variant)] mt-auto flex flex-wrap justify-between items-center gap-3">
        <span className="text-sm text-[var(--color-my-primary)] font-medium bg-[var(--color-my-primary-container)] px-3 py-1.5 rounded-full whitespace-nowrap">
          #{ocorrencia.id} • {ocorrencia.plataforma}
        </span>

        <div className="flex flex-wrap items-center gap-2 w-full sm:w-auto justify-end">
          <button
            onClick={handleOpenAuditoria}
            className="text-sm text-[var(--color-my-primary)] font-medium bg-[var(--color-my-primary-container)] px-4 py-2 rounded-full flex items-center gap-1.5 hover:opacity-80 transition-opacity flex-1 sm:flex-none justify-center"
          >
            <History size={16} /> Auditoria
          </button>

          {ocorrencia.status !== 'CANCELADO' && (
            <button
              onClick={(event) => {
                event.stopPropagation();
                setCancelarModalOpen(true);
              }}
              className="text-sm text-red-700 font-medium bg-red-50 border border-red-200 px-4 py-2 rounded-full flex items-center gap-1.5 hover:bg-red-100 transition-colors flex-1 sm:flex-none justify-center"
            >
              <Trash2 size={16} /> Cancelar
            </button>
          )}

          {config.nextAction && (
            <button
              onClick={(event) => {
                event.stopPropagation();
                setStatusModalOpen(true);
              }}
              disabled={loading}
              className="px-5 py-2 rounded-full bg-[var(--color-my-primary)] text-[var(--color-my-on-primary)] font-medium text-sm hover:opacity-90 disabled:opacity-50 transition-opacity active:scale-95 flex-1 sm:flex-none justify-center"
            >
              {loading ? 'Aguarde...' : `Avançar para ${statusConfig[config.nextAction]?.label || 'Próximo'}`}
            </button>
          )}
        </div>
      </div>

      {statusModalOpen && config.nextAction && (
        <div
          className="fixed inset-0 z-[80] bg-black/45 p-4 flex items-center justify-center"
          onKeyDown={(event) => event.stopPropagation()}
          onClick={(event) => {
            event.stopPropagation();
            if (!loading) {
              setStatusModalOpen(false);
              resetStatusForm();
            }
          }}
        >
          <div
            className="w-full max-w-2xl rounded-3xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-surface)] p-6 shadow-xl"
            onClick={(event) => event.stopPropagation()}
          >
            <h4 className="text-xl font-semibold text-[var(--color-my-on-surface)] mb-2">
              Confirmar mudança para {statusConfig[config.nextAction]?.label || 'Próximo'}
            </h4>
            <p className="text-sm text-[var(--color-my-on-surface-variant)] mb-5">
              Registre responsável e evidências para deixar a ação auditável.
            </p>

            <div className="grid grid-cols-1 gap-4">
              <label className="flex flex-col text-sm font-medium text-[var(--color-my-on-surface)]">
                Responsável pela ação
                <input
                  type="text"
                  value={responsavelNome}
                  onChange={(event) => setResponsavelNome(event.target.value)}
                  placeholder="Nome completo"
                  className="mt-1 px-3 py-2 rounded-xl border border-[var(--color-my-outline)] bg-[var(--color-my-background)]"
                />
              </label>

              <label className="flex flex-col text-sm font-medium text-[var(--color-my-on-surface)]">
                Prova textual
                <textarea
                  value={provaTexto}
                  onChange={(event) => setProvaTexto(event.target.value)}
                  placeholder="Descreva o que foi feito e qual comprovação existe."
                  rows={4}
                  className="mt-1 px-3 py-2 rounded-xl border border-[var(--color-my-outline)] bg-[var(--color-my-background)] resize-y"
                />
              </label>

              <label className="flex flex-col text-sm font-medium text-[var(--color-my-on-surface)]">
                Imagens de comprovação (Opcional)
                <input
                  type="file"
                  multiple
                  accept="image/*"
                  onChange={(event) => {
                    if (event.target.files) {
                      setImagensSelecionadas(Array.from(event.target.files));
                    }
                  }}
                  className="mt-1 px-3 py-2 rounded-xl border border-[var(--color-my-outline)] bg-[var(--color-my-background)] file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-[var(--color-my-primary-container)] file:text-[var(--color-my-on-primary-container)] hover:file:bg-[var(--color-my-primary-container)]/80 cursor-pointer"
                />
              </label>

              <label className="flex flex-col text-sm font-medium text-[var(--color-my-on-surface)]">
                URL da foto de comprovação (opcional)
                <input
                  type="url"
                  value={provaImagemUrl}
                  onChange={(event) => setProvaImagemUrl(event.target.value)}
                  placeholder="https://..."
                  className="mt-1 px-3 py-2 rounded-xl border border-[var(--color-my-outline)] bg-[var(--color-my-background)]"
                />
              </label>
            </div>

            <div className="mt-6 flex items-center justify-end gap-3">
              <button
                type="button"
                onClick={() => {
                  if (!loading) {
                    setStatusModalOpen(false);
                    resetStatusForm();
                  }
                }}
                className="px-4 py-2 rounded-full border border-[var(--color-my-outline)] text-[var(--color-my-on-surface)]"
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={handleStatusUpdate}
                disabled={loading}
                className="px-5 py-2 rounded-full bg-[var(--color-my-primary)] text-[var(--color-my-on-primary)] font-medium disabled:opacity-50"
              >
                {loading ? 'Salvando...' : 'Confirmar e avançar'}
              </button>
            </div>
          </div>
        </div>
      )}

      {auditoriaModalOpen && (
        <div
          className="fixed inset-0 z-[80] bg-black/45 p-4 flex items-center justify-center"
          onKeyDown={(event) => event.stopPropagation()}
          onClick={(event) => {
            event.stopPropagation();
            setAuditoriaModalOpen(false);
          }}
        >
          <div
            className="w-full max-w-3xl max-h-[85vh] flex flex-col rounded-3xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-surface)] shadow-xl overflow-hidden"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="p-6 pb-4 border-b border-[var(--color-my-surface-variant)] flex items-center justify-between">
              <h4 className="text-xl font-semibold text-[var(--color-my-on-surface)]">
                Auditoria e Histórico
              </h4>
              <button
                type="button"
                onClick={() => setAuditoriaModalOpen(false)}
                className="text-[var(--color-my-on-surface-variant)] hover:text-[var(--color-my-on-surface)]"
              >
                Fechar
              </button>
            </div>

            <div className="flex-1 overflow-y-auto p-6 space-y-6">
              {loadingAuditoria ? (
                <p className="text-center text-[var(--color-my-on-surface-variant)]">Carregando auditoria...</p>
              ) : timeline.length === 0 ? (
                <p className="text-center text-[var(--color-my-on-surface-variant)]">Nenhum evento registrado nesta ocorrência.</p>
              ) : (
                <div className="relative border-l-2 border-[var(--color-my-surface-variant)] ml-3 space-y-8 pb-4">
                  {timeline.map((evento) => (
                    <div key={evento.id} className="relative pl-6">
                      <span className="absolute -left-[9px] top-1 w-4 h-4 rounded-full bg-[var(--color-my-primary)] ring-4 ring-[var(--color-my-surface)]" />
                      <div className="mb-1 text-xs font-semibold text-[var(--color-my-primary)] uppercase tracking-wider">
                        {evento.status.replace('_', ' ')}
                      </div>
                      <div className="text-sm text-[var(--color-my-on-surface-variant)] mb-2 flex flex-col gap-0.5">
                        <span className="font-medium text-[var(--color-my-on-surface)]">
                          Por: {evento.responsavelNome || evento.autor || 'Sistema'}
                        </span>
                        <span>{format(new Date(evento.data), "dd/MM/yyyy 'às' HH:mm", { locale: ptBR })}</span>
                      </div>
                      
                      <div className="bg-[var(--color-my-surface-variant)]/30 rounded-2xl p-4 mt-3">
                        {evento.provaTexto ? (
                          <p className="text-sm text-[var(--color-my-on-surface)] whitespace-pre-wrap">{evento.provaTexto}</p>
                        ) : (
                          <p className="text-sm text-[var(--color-my-on-surface)] italic">{evento.descricao}</p>
                        )}

                        {evento.provaImagemUrl && (
                          <div className="mt-4">
                            <a href={evento.provaImagemUrl} target="_blank" rel="noopener noreferrer" className="text-sm text-[var(--color-my-primary)] hover:underline inline-flex items-center gap-1">
                              <ImageIcon size={16} /> Link externo anexado
                            </a>
                          </div>
                        )}

                        {evento.imagensUrl && evento.imagensUrl.length > 0 && (
                          <div className="mt-4">
                            <p className="text-xs font-medium text-[var(--color-my-on-surface-variant)] mb-2 uppercase">Imagens de comprovação:</p>
                            <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                              {evento.imagensUrl.map((url, i) => {
                                const finalUrl = getImagemUrl(url) ?? url;
                                return (
                                <button key={i} type="button" onClick={() => setImagemAmpliada(finalUrl)} className="block w-full aspect-video rounded-xl overflow-hidden border border-[var(--color-my-outline)]/20 hover:opacity-90 transition-opacity">
                                  <img src={finalUrl} alt={`Evidência ${i + 1}`} className="w-full h-full object-cover" />
                                </button>
                              )})}
                            </div>
                          </div>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {ocorrencia.status === 'CANCELADO' && ocorrencia.motivoCancelamento && (
        <div className="mt-3 p-3 rounded-2xl bg-gray-50 border border-gray-200 text-sm text-gray-600 space-y-1">
          <p><span className="font-medium">Cancelado por:</span> {ocorrencia.canceladoPor}</p>
          <p><span className="font-medium">Motivo:</span> {ocorrencia.motivoCancelamento}</p>
          {ocorrencia.dataCancelamento && (
            <p><span className="font-medium">Em:</span> {format(new Date(ocorrencia.dataCancelamento), "dd/MM/yyyy 'às' HH:mm", { locale: ptBR })}</p>
          )}
        </div>
      )}

      {cancelarModalOpen && (
        <div
          className="fixed inset-0 z-[80] bg-black/45 p-4 flex items-center justify-center"
          onKeyDown={(event) => event.stopPropagation()}
          onClick={(event) => {
            event.stopPropagation();
            if (!loadingCancelar) setCancelarModalOpen(false);
          }}
        >
          <div
            className="w-full max-w-lg rounded-3xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-surface)] p-6 shadow-xl"
            onClick={(event) => event.stopPropagation()}
          >
            <h4 className="text-xl font-semibold text-[var(--color-my-on-surface)] mb-1 flex items-center gap-2">
              <Trash2 size={20} className="text-red-600" /> Cancelar Ocorrência
            </h4>
            <p className="text-sm text-[var(--color-my-on-surface-variant)] mb-5">
              Esta ação não apaga o registro — ele fica arquivado com responsável, motivo e data.
            </p>

            <div className="grid grid-cols-1 gap-4">
              <label className="flex flex-col text-sm font-medium text-[var(--color-my-on-surface)]">
                Responsável pelo cancelamento
                <input
                  type="text"
                  value={canceladoPor}
                  onChange={(e) => setCanceladoPor(e.target.value)}
                  placeholder="Nome completo"
                  className="mt-1 px-3 py-2 rounded-xl border border-[var(--color-my-outline)] bg-[var(--color-my-background)]"
                />
              </label>

              <label className="flex flex-col text-sm font-medium text-[var(--color-my-on-surface)]">
                Motivo do cancelamento
                <textarea
                  value={motivoCancelamento}
                  onChange={(e) => setMotivoCancelamento(e.target.value)}
                  placeholder="Descreva o motivo (mínimo 10 caracteres)"
                  rows={3}
                  className="mt-1 px-3 py-2 rounded-xl border border-[var(--color-my-outline)] bg-[var(--color-my-background)] resize-y"
                />
              </label>
            </div>

            <div className="mt-6 flex items-center justify-end gap-3">
              <button
                type="button"
                onClick={() => { if (!loadingCancelar) setCancelarModalOpen(false); }}
                className="px-4 py-2 rounded-full border border-[var(--color-my-outline)] text-[var(--color-my-on-surface)]"
              >
                Voltar
              </button>
              <button
                type="button"
                onClick={handleCancelar}
                disabled={loadingCancelar}
                className="px-5 py-2 rounded-full bg-red-600 text-white font-medium disabled:opacity-50 hover:bg-red-700 transition-colors"
              >
                {loadingCancelar ? 'Cancelando...' : 'Confirmar cancelamento'}
              </button>
            </div>
          </div>
        </div>
      )}

      {imagemAmpliada && (
        <div
          className="fixed inset-0 z-[90] bg-black/90 p-4 flex items-center justify-center cursor-pointer"
          onClick={(event) => {
            event.stopPropagation();
            setImagemAmpliada(null);
          }}
          onKeyDown={(e) => e.stopPropagation()}
        >
          <div className="relative max-w-[95vw] max-h-[95vh] flex flex-col items-center cursor-default" onClick={(e) => e.stopPropagation()}>
            <button 
              onClick={() => setImagemAmpliada(null)}
              className="absolute -top-10 right-0 text-white hover:text-gray-300 font-medium px-4 py-2"
            >
              Fechar
            </button>
            <img src={imagemAmpliada} alt="Evidência ampliada" className="max-w-full max-h-[90vh] object-contain rounded-xl shadow-2xl" />
          </div>
        </div>
      )}
    </div>
  );
};

export default OcorrenciaCard;
