import axios from 'axios';
import type { Ocorrencia, Estatisticas, EstatisticasPeriodo, RankingBairro, TimelineEvento, HeatmapPonto } from '../types';

const baseURL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

export const getImagemUrl = (path: string | null | undefined): string | null => {
  if (!path) return null;
  if (path.startsWith('http')) return path;
  return `http://localhost:8080${path}`;
};

const api = axios.create({
  baseURL,
  headers: {
    'ngrok-skip-browser-warning': 'true',
  },
});

export const getOcorrencias = async (page = 0, size = 20) => {
  const response = await api.get<{ content: Ocorrencia[], totalPages: number }>(`/ocorrencias?page=${page}&size=${size}&sort=dataCriacao,desc`);
  return response.data;
};

export const getEstatisticas = async () => {
  const response = await api.get<Estatisticas>('/ocorrencias/estatisticas');
  return response.data;
};

export const getEstatisticasPeriodo = async (dias: number) => {
  const response = await api.get<EstatisticasPeriodo>(`/ocorrencias/estatisticas/periodo?dias=${dias}`);
  return response.data;
};

export const getRankingBairros = async () => {
  const response = await api.get<RankingBairro[]>('/ocorrencias/ranking/bairros?limite=5');
  return response.data;
};

export const getHeatmap = async () => {
  const response = await api.get<HeatmapPonto[]>('/ocorrencias/geo/heatmap');
  return response.data;
};

export const exportarCSV = async (status?: string, tipo?: string) => {
  const params = new URLSearchParams();
  if (status && status !== 'TODOS') params.append('status', status);
  if (tipo && tipo !== 'TODOS') params.append('tipo', tipo);
  const response = await api.get(`/ocorrencias/exportar/csv?${params.toString()}`, {
    responseType: 'blob',
  });
  const url = URL.createObjectURL(response.data);
  const link = document.createElement('a');
  link.href = url;
  link.download = `ocorrencias-${new Date().toISOString().slice(0, 10)}.csv`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
};

interface AtualizarStatusPayload {
  status: string;
  responsavelNome: string;
  provaTexto: string;
  provaImagemUrl?: string;
  imagens?: File[];
}

export const atualizarStatus = async (id: number, payload: AtualizarStatusPayload) => {
  const formData = new FormData();
  formData.append('status', payload.status);
  formData.append('responsavelNome', payload.responsavelNome);
  formData.append('provaTexto', payload.provaTexto);
  if (payload.provaImagemUrl) {
    formData.append('provaImagemUrl', payload.provaImagemUrl);
  }
  if (payload.imagens && payload.imagens.length > 0) {
    payload.imagens.forEach((file) => {
      formData.append('imagens', file);
    });
  }

  const response = await api.patch<Ocorrencia>(`/ocorrencias/${id}/status`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  return response.data;
};

export const cancelarOcorrencia = async (id: number, canceladoPor: string, motivo: string) => {
  const response = await api.delete<Ocorrencia>(`/ocorrencias/${id}`, {
    data: { canceladoPor, motivo },
  });
  return response.data;
};

export const getOcorrenciaTimeline = async (id: number) => {
  const normalize = (eventos: Array<Partial<TimelineEvento> & Record<string, unknown>>): TimelineEvento[] => {
    return eventos.map((evento, index) => {
      const status = String(evento.status || evento.statusNovo || 'ABERTO');
      const data = String(evento.data || evento.dataAlteracao || new Date().toISOString());

      return {
        id: (evento.id as number | string | undefined) || `timeline-${id}-${index}`,
        status,
        descricao: String(
          evento.descricao ||
          evento.provaTexto ||
          evento.observacao ||
          `Status alterado para ${status}`
        ),
        data,
        autor: (evento.autor as string | undefined) || (evento.responsavelNome as string | undefined) || 'Equipe Civitas',
        responsavelNome: (evento.responsavelNome as string | undefined) || null,
        provaTexto: (evento.provaTexto as string | undefined) || null,
        provaImagemUrl: (evento.provaImagemUrl as string | undefined) || null,
        imagensUrl: (evento.imagensUrl as string[] | undefined) || [],
        observacao: (evento.observacao as string | undefined) || null,
      };
    });
  };

  const parsePayload = (payload: TimelineEvento[] | { content?: TimelineEvento[] }) => {
    if (Array.isArray(payload)) {
      return normalize(payload as Array<Partial<TimelineEvento> & Record<string, unknown>>);
    }

    return normalize((payload.content || []) as Array<Partial<TimelineEvento> & Record<string, unknown>>);
  };

  try {
    const response = await api.get<TimelineEvento[] | { content?: TimelineEvento[] }>(`/ocorrencias/${id}/timeline`);
    return parsePayload(response.data);
  } catch (error) {
    if (axios.isAxiosError(error) && error.response?.status !== 404) {
      throw error;
    }

    const fallbackResponse = await api.get<TimelineEvento[] | { content?: TimelineEvento[] }>(`/ocorrencias/${id}/historico`);
    return parsePayload(fallbackResponse.data);
  }
};

export default api;
