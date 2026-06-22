import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { 
  DollarSign, 
  Calendar, 
  Home, 
  CheckCircle2, 
  AlertCircle, 
  Clock, 
  Plus, 
  Edit2, 
  Trash2, 
  RefreshCw, 
  Filter, 
  Search,
  FileText
} from 'lucide-react';
import {
  getCuotas,
  createCuota,
  updateCuota,
  deleteCuota,
  getApartamentos
} from '../services/api';

const ESTADOS = ['PENDIENTE', 'PAGADA', 'VENCIDA'];

const StatusBadge = ({ estado }) => {
  const configs = {
    PAGADA: { color: 'bg-emerald-50 text-emerald-700 border-emerald-100', icon: CheckCircle2 },
    PENDIENTE: { color: 'bg-amber-50 text-amber-700 border-amber-100', icon: Clock },
    VENCIDA: { color: 'bg-red-50 text-red-700 border-red-100', icon: AlertCircle },
  };
  const config = configs[estado] || { color: 'bg-gray-100 text-gray-600 border-gray-200', icon: FileText };
  const Icon = config.icon;

  return (
    <span className={`inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[10px] font-bold border ${config.color} uppercase tracking-wider`}>
      <Icon size={12} />
      {estado}
    </span>
  );
};

export default function Cuotas() {
  const [cuotas, setCuotas] = useState([]);
  const [apartamentos, setApartamentos] = useState([]);
  const [filtroEstado, setFiltroEstado] = useState('');
  const [filtroApartamento, setFiltroApartamento] = useState('');
  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [refrescando, setRefrescando] = useState(false);
  const [guardando, setGuardando] = useState(false);

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const cargar = async () => {
    try {
      setCargando(true);
      const [dataCuotas, dataApartamentos] = await Promise.all([
        getCuotas(),
        getApartamentos(),
      ]);
      setCuotas(dataCuotas || []);
      setApartamentos(dataApartamentos || []);
    } catch (error) {
      console.error('Error cargando cuotas:', error);
      setCuotas([]);
    } finally {
      setCargando(false);
    }
  };

  const refrescar = async () => {
    setRefrescando(true);
    await cargar();
    setRefrescando(false);
  };

  useEffect(() => {
    cargar();
  }, []);

  const abrirCrear = () => {
    setEditando(null);
    reset({ monto: '', mesPago: '', estado: 'PENDIENTE', descripcion: '' });
    setModalAbierto(true);
  };

  const abrirEditar = (cuota) => {
    setEditando(cuota);
    reset({ ...cuota, apartamento: cuota.apartamento?.id });
    setModalAbierto(true);
  };

  const cerrar = () => { setModalAbierto(false); setEditando(null); };

  const onSubmit = async (data) => {
    try {
      setGuardando(true);
      const payload = {
        ...data,
        monto: parseFloat(data.monto),
        apartamento: { id: parseInt(data.apartamento) },
      };
      if (editando) {
        await updateCuota(editando.id, payload);
      } else {
        await createCuota(payload);
      }
      cerrar();
      await cargar();
    } catch (error) {
      console.error('Error guardando cuota:', error);
    } finally {
      setGuardando(false);
    }
  };

  const eliminar = async (id) => {
    if (!window.confirm('¿Eliminar esta cuota?')) return;
    try {
      await deleteCuota(id);
      await cargar();
    } catch (error) {
      console.error('Error eliminando cuota:', error);
    }
  };

  const filtradas = cuotas.filter(c => {
    const estadoOk = !filtroEstado || c.estado === filtroEstado;
    const aptOk = !filtroApartamento || String(c.apartamento?.id) === filtroApartamento;
    return estadoOk && aptOk;
  });

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-prados-dark font-elegant tracking-tight">Cuentas de Administración</h2>
          <p className="text-sm text-prados-gray">Control de pagos mensuales por unidad</p>
        </div>
        <div className="flex gap-3">
          <button
            className="p-2.5 text-prados-gray bg-white border border-gray-200 rounded-xl hover:bg-gray-50 transition-all shadow-sm"
            onClick={refrescar}
            disabled={refrescando}
          >
            <RefreshCw size={18} className={refrescando ? 'animate-spin' : ''} />
          </button>
          <button className="btn-prados-primary shadow-lg shadow-emerald-900/10" onClick={abrirCrear}>
            <Plus size={18} />
            Nueva Cuota
          </button>
        </div>
      </div>

      <div className="flex flex-wrap items-center gap-3">
        <div className="relative">
          <Filter className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" size={14} />
          <select 
            value={filtroEstado} 
            onChange={e => setFiltroEstado(e.target.value)}
            className="pl-9 pr-8 py-2 bg-white border border-gray-200 rounded-xl text-[11px] font-bold focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none cursor-pointer"
          >
            <option value="">Todos los Estados</option>
            {ESTADOS.map(e => <option key={e} value={e}>{e}</option>)}
          </select>
        </div>
        <div className="relative">
          <Home className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" size={14} />
          <select 
            value={filtroApartamento} 
            onChange={e => setFiltroApartamento(e.target.value)}
            className="pl-9 pr-8 py-2 bg-white border border-gray-200 rounded-xl text-[11px] font-bold focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none cursor-pointer"
          >
            <option value="">Todas las Unidades</option>
            {apartamentos.map(a => (
              <option key={a.id} value={a.id}>Bloque {a.bloque} — APT {a.numero}</option>
            ))}
          </select>
        </div>
      </div>

      <div className="card-prados overflow-hidden px-0 py-0 border-gray-200/60 shadow-xl">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-gray-50/50 border-b border-gray-100">
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Unidad Residencial</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Periodo / Mes</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-right">Monto</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-center">Estado</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50 bg-white">
              {cargando ? (
                <tr><td colSpan={5} className="px-6 py-20 text-center text-prados-gray animate-pulse font-medium">Buscando obligaciones...</td></tr>
              ) : filtradas.length === 0 ? (
                <tr><td colSpan={5} className="px-6 py-20 text-center text-prados-gray italic">No se encontraron cuotas para este periodo</td></tr>
              ) : (
                filtradas.map(c => (
                  <tr key={c.id} className="hover:bg-gray-50/50 transition-colors group">
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-2 text-xs font-bold text-prados-dark">
                        <Home size={14} className="text-prados-teal" />
                        {c.apartamento ? `Bloque ${c.apartamento.bloque} — ${c.apartamento.numero}` : 'Sin asignar'}
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-2 text-xs font-medium text-prados-gray">
                        <Calendar size={14} className="text-gray-400" />
                        {c.mesPago}
                      </div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <span className="text-sm font-bold text-prados-dark">${c.monto?.toLocaleString('es-CO')}</span>
                    </td>
                    <td className="px-6 py-4 text-center">
                      <StatusBadge estado={c.estado} />
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex justify-end gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                        <button className="p-2 text-prados-teal hover:bg-teal-50 rounded-lg transition-colors" onClick={() => abrirEditar(c)}>
                          <Edit2 size={16} />
                        </button>
                        <button className="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors" onClick={() => eliminar(c.id)}>
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {modalAbierto && (
        <div className="fixed inset-0 z-[70] flex items-center justify-center p-4">
          <div className="absolute inset-0 bg-prados-dark/60 backdrop-blur-md" onClick={cerrar}></div>
          <div className="relative bg-white rounded-3xl shadow-2xl w-full max-w-xl p-8 animate-in zoom-in-95 duration-200">
            <h3 className="text-xl font-bold font-elegant text-prados-dark mb-6">
              {editando ? 'Modificar Cuota' : 'Nueva Obligación'}
            </h3>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Apartamento</label>
                  <select className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none" {...register('apartamento', { required: 'Campo obligatorio' })}>
                    <option value="">Seleccionar...</option>
                    {apartamentos.map(a => (
                      <option key={a.id} value={a.id}>Bloque {a.bloque} — {a.numero}</option>
                    ))}
                  </select>
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Mes (AAAA-MM)</label>
                  <input placeholder="2025-03" className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-teal/20 outline-none" {...register('mesPago', { required: 'Campo obligatorio' })} />
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Monto COP</label>
                  <div className="relative">
                    <DollarSign className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" size={14} />
                    <input type="number" step="0.01" className="pl-9 w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-teal/20 outline-none" {...register('monto', { required: 'Campo obligatorio' })} />
                  </div>
                </div>
                <div className="space-y-1">
                  <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Estado</label>
                  <select className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-teal/20 outline-none appearance-none" {...register('estado')}>
                    {ESTADOS.map(e => <option key={e} value={e}>{e}</option>)}
                  </select>
                </div>
              </div>
              
              <div className="space-y-1">
                <label className="text-[10px] font-bold text-gray-400 uppercase tracking-widest">Observaciones</label>
                <textarea className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-teal/20 outline-none min-h-[80px]" {...register('descripcion')} />
              </div>

              <div className="flex justify-end gap-3 mt-8">
                <button type="button" className="px-6 py-2 text-sm font-bold text-gray-400 hover:text-prados-dark transition-colors" onClick={cerrar}>Cancelar</button>
                <button type="submit" disabled={guardando} className="btn-prados-primary shadow-lg shadow-emerald-900/10">
                  {guardando ? 'Sincronizando...' : 'Procesar Cuota'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
