export interface Ocorrencia {
  id: number;
  protocolo?: string | null;
  descricao: string;
  enderecoAproximado?: string | null;
  latitude: number;
  longitude: number;
  tipo: string;
  status: string;
  plataforma: string;
  dataCriacao: string;
  dataAtualizacao: string;
  imagemUrl: string | null;
  temImagem?: boolean;
  canceladoPor?: string | null;
  motivoCancelamento?: string | null;
  dataCancelamento?: string | null;
}

export interface TimelineEvento {
  id?: number | string;
  status: string;
  descricao: string;
  data: string;
  autor?: string | null;
  responsavelNome?: string | null;
  provaTexto?: string | null;
  provaImagemUrl?: string | null;
  imagensUrl?: string[] | null;
  observacao?: string | null;
}

export interface Estatisticas {
  total?: number;
  totalOcorrencias: number;
  porStatus: Record<string, number>;
  porTipo: Record<string, number>;
  porPlataforma?: Record<string, number>;
  tempoMedioResolucaoDiasPorTipo: Record<string, number>;
  criadasMesAtual: number;
  criadasMesPassado: number;
  ultimaAtualizacao?: string;
}

export interface EstatisticasPeriodo {
  totalOcorrencias: number;
  porStatus: Record<string, number>;
  porTipo: Record<string, number>;
  diasConsiderados: number;
  dataInicio: string;
  dataFim: string;
}

export interface RankingBairro {
  enderecoAproximado: string;
  total: number;
}

export interface HeatmapPonto {
  latitude: number;
  longitude: number;
  peso: number;
}
