import { DollarSign } from 'lucide-react';

export default function PayrollPage() {
  return (
    <div className="flex flex-col items-center justify-center py-24 text-slate-400">
      <DollarSign size={48} className="mb-4 opacity-30" />
      <h2 className="text-lg font-semibold text-slate-600 mb-1">Payroll</h2>
      <p className="text-sm">Payroll module is coming soon.</p>
    </div>
  );
}
