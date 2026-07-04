import { useEffect, useMemo, useState } from 'react';
import { CircleMarker, MapContainer, Popup, TileLayer, useMap } from 'react-leaflet';
import { getOcorrencias } from '../services/api';
import type { Ocorrencia } from '../types';
import L from 'leaflet';
import 'leaflet.heat';

interface HeatPoint {
  lat: number;
  lng: number;
  intensity: number;
  ocorrencia: Ocorrencia;
}

const statusWeight: Record<string, number> = {
  ABERTO: 1,
  EM_ANALISE: 0.7,
  RESOLVIDO: 0.35,
};

const formatProtocolo = (ocorrencia: Ocorrencia) => {
  if (ocorrencia.protocolo) {
    return ocorrencia.protocolo;
  }

  return `CIV-${String(ocorrencia.id).padStart(6, '0')}`;
};

const HeatLayer = ({ points }: { points: HeatPoint[] }) => {
  const map = useMap();

  useEffect(() => {
    const layerFactory = (L as unknown as {
      heatLayer: (latlngs: Array<[number, number, number]>, options?: Record<string, unknown>) => L.Layer;
    }).heatLayer;

    const layer = layerFactory(
      points.map((point) => [point.lat, point.lng, point.intensity]),
      {
        radius: 32,
        blur: 24,
        maxZoom: 17,
        minOpacity: 0.35,
        gradient: {
          0.2: '#E8DEF8',
          0.45: '#9A82DB',
          0.7: '#6750A4',
          1.0: '#B3261E',
        },
      }
    );

    layer.addTo(map);
    return () => {
      map.removeLayer(layer);
    };
  }, [map, points]);

  return null;
};

const MapaOcorrencias = () => {
  const [ocorrencias, setOcorrencias] = useState<Ocorrencia[]>([]);
  const [loading, setLoading] = useState(true);
  const [statusSelecionado, setStatusSelecionado] = useState('TODOS');
  const [tipoSelecionado, setTipoSelecionado] = useState('TODOS');

  useEffect(() => {
    const fetchDados = async () => {
      setLoading(true);
      try {
        const data = await getOcorrencias(0, 500);
        setOcorrencias(data.content || []);
      } catch (error) {
        console.error('Erro ao carregar ocorrências para o mapa', error);
      } finally {
        setLoading(false);
      }
    };

    fetchDados();
  }, []);

  const statusDisponiveis = useMemo(() => {
    const valores = Array.from(new Set(ocorrencias.map((o) => o.status).filter(Boolean)));
    return ['TODOS', ...valores.sort()];
  }, [ocorrencias]);

  const tiposDisponiveis = useMemo(() => {
    const valores = Array.from(new Set(ocorrencias.map((o) => o.tipo).filter(Boolean)));
    return ['TODOS', ...valores.sort()];
  }, [ocorrencias]);

  const ocorrenciasFiltradas = useMemo(() => {
    return ocorrencias.filter((ocorrencia) => {
      const okStatus = statusSelecionado === 'TODOS' || ocorrencia.status === statusSelecionado;
      const okTipo = tipoSelecionado === 'TODOS' || ocorrencia.tipo === tipoSelecionado;
      return okStatus && okTipo;
    });
  }, [ocorrencias, statusSelecionado, tipoSelecionado]);

  const points = useMemo<HeatPoint[]>(() => {
    return ocorrenciasFiltradas
      .filter((ocorrencia) => Number.isFinite(ocorrencia.latitude) && Number.isFinite(ocorrencia.longitude))
      .map((ocorrencia) => ({
        lat: ocorrencia.latitude,
        lng: ocorrencia.longitude,
        intensity: statusWeight[ocorrencia.status] || 0.5,
        ocorrencia,
      }));
  }, [ocorrenciasFiltradas]);

  const mapCenter = useMemo<[number, number]>(() => {
    if (points.length === 0) {
      return [-23.55052, -46.633308];
    }

    const latSum = points.reduce((acc, point) => acc + point.lat, 0);
    const lngSum = points.reduce((acc, point) => acc + point.lng, 0);

    return [latSum / points.length, lngSum / points.length];
  }, [points]);

  return (
    <section className="fade-in max-w-7xl mx-auto space-y-6">
      <header className="flex flex-col gap-2">
        <h2 className="text-3xl lg:text-4xl font-bold text-[var(--color-my-on-background)] tracking-tight">Mapa Geográfico</h2>
        <p className="text-[var(--color-my-on-surface-variant)]">
          Radar de calor em tempo real para visualizar concentração de ocorrências na cidade.
        </p>

        <div className="mt-3 grid grid-cols-1 md:grid-cols-2 gap-3">
          <label className="flex flex-col gap-1.5 text-sm text-[var(--color-my-on-surface-variant)]">
            Filtrar por Status
            <select
              value={statusSelecionado}
              onChange={(e) => setStatusSelecionado(e.target.value)}
              className="rounded-xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-surface)] px-3 py-2 text-[var(--color-my-on-surface)] outline-none focus:ring-2 focus:ring-[var(--color-my-primary)]"
            >
              {statusDisponiveis.map((status) => (
                <option key={status} value={status}>{status}</option>
              ))}
            </select>
          </label>

          <label className="flex flex-col gap-1.5 text-sm text-[var(--color-my-on-surface-variant)]">
            Filtrar por Tipo
            <select
              value={tipoSelecionado}
              onChange={(e) => setTipoSelecionado(e.target.value)}
              className="rounded-xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-surface)] px-3 py-2 text-[var(--color-my-on-surface)] outline-none focus:ring-2 focus:ring-[var(--color-my-primary)]"
            >
              {tiposDisponiveis.map((tipo) => (
                <option key={tipo} value={tipo}>{tipo}</option>
              ))}
            </select>
          </label>
        </div>
      </header>

      {loading ? (
        <div className="h-[70vh] rounded-3xl border border-[var(--color-my-surface-variant)] bg-[var(--color-my-surface)] animate-pulse" />
      ) : points.length === 0 ? (
        <div className="text-center py-20 bg-[var(--color-my-surface)] rounded-3xl border border-[var(--color-my-surface-variant)]">
          <p className="text-xl text-[var(--color-my-on-surface-variant)]">
            {ocorrenciasFiltradas.length === 0
              ? 'Nenhuma ocorrência encontrada com os filtros selecionados.'
              : 'Sem coordenadas válidas para montar o mapa.'}
          </p>
        </div>
      ) : (
        <div className="rounded-3xl border border-[var(--color-my-surface-variant)] overflow-hidden shadow-sm">
          <div className="h-[70vh] w-full">
            <MapContainer center={mapCenter} zoom={13} scrollWheelZoom className="h-full w-full z-0">
              <TileLayer
                attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>'
                url="https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png"
              />

              <HeatLayer points={points} />

              {points.map((point) => (
                <CircleMarker
                  key={point.ocorrencia.id}
                  center={[point.lat, point.lng]}
                  radius={7}
                  pathOptions={{ color: '#6750A4', fillColor: '#B3261E', fillOpacity: 0.45 }}
                >
                  <Popup>
                    <div className="text-sm space-y-1">
                      <p className="font-semibold">Protocolo {formatProtocolo(point.ocorrencia)}</p>
                      <p>{point.ocorrencia.descricao}</p>
                      {point.ocorrencia.enderecoAproximado && <p className="text-gray-500">{point.ocorrencia.enderecoAproximado}</p>}
                    </div>
                  </Popup>
                </CircleMarker>
              ))}
            </MapContainer>
          </div>
        </div>
      )}

      <div className="flex flex-wrap gap-3 text-sm text-[var(--color-my-on-surface-variant)]">
        <span className="px-3 py-1.5 rounded-full bg-[#E8DEF8] text-[var(--color-my-on-secondary-container)]">Baixa intensidade</span>
        <span className="px-3 py-1.5 rounded-full bg-[#9A82DB] text-white">Média intensidade</span>
        <span className="px-3 py-1.5 rounded-full bg-[#B3261E] text-white">Alta intensidade</span>
      </div>
    </section>
  );
};

export default MapaOcorrencias;
