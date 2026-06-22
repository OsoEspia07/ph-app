import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Plus, Edit2, Trash2, FileText, User, CreditCard, Calendar, Filter, RefreshCw } from 'lucide-react';
import { getFacturas, createFactura, updateFactura, deleteFactura } from '../services/api';

export default function Facturas() {
  const [items, setItems] = useState([]);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [cargando, setCargando] = useState(true);

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const cargar = async () => {
    try {
      setCargando(true);
      const data = await getFacturas();
      setItems(data || []);
    } catch (error) {
      console.error('Error cargando facturas:', error);
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => { cargar(); }, []);

  const abrirCrear = () => {
    setEditando(null);
    reset({ facId: '', fecha: '', proveedor: '', concepto: '', montoCop: '', fechaVencimiento: '', estado: 'PENDIENTE' });
    setModalAbierto(true);
  };

  const abrirEditar = (elem) => {
    setEditando(elem);
    reset({ ...elem });
    setModalAbierto(true);
  };

  const cerrar = () => { setModalAbierto(false); setEditando(null); };

  const onSubmit = async (data) => {
    const payload = { ...data, montoCop: parseFloat(data.montoCop || 0) };
    if (editando) {
      await updateFactura(editando.facId, payload);
    } else {
      await createFactura(payload);
    }
    cerrar();
    cargar();
  };

  const eliminar = async (id) => {
    if (!window.confirm('¿Eliminar esta factura?')) return;
    await deleteFactura(id);
    cargar();
  };

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-prados-dark font-elegant">Facturas de Egresos</h2>
          <p className="text-sm text-prados-gray">Gestión de pagos y proveedores</p>
        </div>
        <button className="btn-prados-primary group shadow-lg shadow-emerald-900/10" onClick={abrirCrear}>
          <Plus size={18} className="group-hover:rotate-90 transition-transform" />
          Nueva Factura
        </button>
      </div>

      <div className="card-prados overflow-hidden px-0 py-0 border-gray-200/60">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-gray-50/50 border-b border-gray-100">
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">No. Factura</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Proveedor</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest">Concepto</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-right">Monto</th>
                <th className="px-6 py-4 text-[10px] font-bold text-prados-gray uppercase tracking-widest text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {items.length === 0 ? (
                <tr>
                  <td colSpan={5} className="px-6 py-12 text-center text-prados-gray italic">
                    {cargando ? 'Cargando datos...' : 'No hay facturas registradas'}
                  </td>
                </tr>
              ) : (
                items.map(elem => (
                  <tr key={elem.facId} className="hover:bg-gray-50/50 transition-colors group">
                    <td className="px-6 py-4 font-mono text-xs font-semibold text-prados-teal">{elem.facId}</td>
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-2">
                        <User size={14} className="text-gray-400" />
                        <span className="font-bold text-prados-dark">{elem.proveedor}</span>
                      </div>
                    </td>
                    <td className="px-6 py-4 text-xs font-medium text-prados-gray max-w-xs truncate" title={elem.concepto}>
                      {elem.concepto}
                    </td>
                    <td className="px-6 py-4 text-right font-bold text-emerald-700">
                      ${elem.montoCop?.toLocaleString()}
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex justify-end gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
                        <button className="p-2 text-prados-teal hover:bg-teal-50 rounded-lg transition-colors" onClick={() => abrirEditar(elem)}>
                          <Edit2 size={16} />
                        </button>
                        <button className="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors" onClick={() => eliminar(elem.facId)}>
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
        <div className="fixed inset-0 z-[60] flex items-center justify-center p-4">
          <div className="absolute inset-0 bg-prados-dark/40 backdrop-blur-sm" onClick={cerrar}></div>
          <div className="relative bg-white rounded-3xl shadow-2xl w-full max-w-xl p-8 animate-in zoom-in-95 duration-200">
            <h3 className="text-xl font-bold font-elegant text-prados-dark mb-6">
              {editando ? 'Editar Factura' : 'Nueva Factura'}
            </h3>
            <form onSubmit={handleSubmit(onSubmit)} className="grid grid-cols-2 gap-4">
              <div className="space-y-1 col-span-2 md:col-span-1">
                <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Número de Factura</label>
                <input className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none" {...register('facId', { required: 'Campo obligatorio' })} readOnly={!!editando} />
              </div>
              <div className="space-y-1 col-span-2 md:col-span-1">
                <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Proveedor</label>
                <input className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none" {...register('proveedor')} />
              </div>
              <div className="space-y-1 col-span-2">
                <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Concepto de Gasto</label>
                <textarea className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none min-h-[100px]" {...register('concepto')} />
              </div>
              <div className="space-y-1">
                <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Monto Total</label>
                <div className="relative">
                  <CreditCard className="absolute left-3 top-1/2 -translate-y-1/2 text-prados-gray" size={14} />
                  <input type="number" step="0.01" className="pl-9 w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none" {...register('montoCop')} />
                </div>
              </div>
              <div className="space-y-1">
                <label className="text-[10px] font-bold text-prados-gray uppercase tracking-wider">Fecha Factura</label>
                <input type="date" className="w-full px-4 py-2 border border-gray-200 rounded-xl text-sm focus:ring-2 focus:ring-prados-emerald/20 outline-none" {...register('fecha', { required: 'Campo obligatorio' })} />
              </div>
              <div className="flex justify-end gap-3 mt-6 col-span-2">
                <button type="button" className="px-6 py-2 text-sm font-bold text-prados-gray hover:bg-gray-100 rounded-xl transition-all" onClick={cerrar}>Cancelar</button>
                <button type="submit" className="btn-prados-primary shadow-lg shadow-emerald-900/10">Registrar Factura</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
