import { Activity, AlertCircle, CheckCircle2, Inbox } from 'lucide-react';

interface StatsWidgetProps {
  total: number;
  porStatus: Record<string, number>;
}

const StatsWidget = ({ total, porStatus }: StatsWidgetProps) => {
  const cards = [
    {
      title: 'Total',
      value: total || 0,
      icon: <Inbox size={32} className="text-[var(--color-my-primary)]" />,
      colorClass: 'bg-[var(--color-my-primary-container)] text-[var(--color-my-on-primary-container)]',
    },
    {
      title: 'Abertas',
      value: porStatus['ABERTO'] || 0,
      icon: <AlertCircle size={32} className="text-[#B3261E]" />,
      colorClass: 'bg-[#F9DEDC] text-[#410E0B]',
    },
    {
      title: 'Em Análise',
      value: porStatus['EM_ANALISE'] || 0,
      icon: <Activity size={32} className="text-[#B3261E]" />,
      colorClass: 'bg-[#FFD8E4] text-[#31111D]',
    },
    {
      title: 'Resolvidas',
      value: porStatus['RESOLVIDO'] || 0,
      icon: <CheckCircle2 size={32} className="text-[#386A20]" />,
      colorClass: 'bg-[#B8F397] text-[#042100]',
    },
  ];

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      {cards.map((card, idx) => (
        <div
          key={idx}
          className={`${card.colorClass} p-6 rounded-3xl flex flex-col justify-between items-start shadow-sm transition-transform hover:scale-[1.02]`}
        >
          <div className="flex justify-between w-full items-start mb-4">
            <span className="font-medium text-lg leading-tight w-2/3">{card.title}</span>
            {card.icon}
          </div>
          <span className="text-4xl font-semibold tracking-tighter">{card.value}</span>
        </div>
      ))}
    </div>
  );
};

export default StatsWidget;
