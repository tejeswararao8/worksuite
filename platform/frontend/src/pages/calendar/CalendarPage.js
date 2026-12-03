import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, ChevronLeft, ChevronRight, CalendarDays, MessageSquare } from 'lucide-react';
import { calendarApi } from '../../api/services';
import { useNavigate } from 'react-router-dom';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
const MONTHS = ['January','February','March','April','May','June','July','August','September','October','November','December'];

const TYPE_COLOR = {
  HOLIDAY: 'red', COMPANY_EVENT: 'indigo', BIRTHDAY: 'pink',
  ANNIVERSARY: 'purple', MEETING: 'blue', LEAVE: 'yellow', CUSTOM: 'gray',
};

function pad(n) { return String(n).padStart(2, '0'); }

export default function CalendarPage() {
  const qc = useQueryClient();
  const navigate = useNavigate();
  const today = new Date();
  const [year, setYear] = useState(today.getFullYear());
  const [month, setMonth] = useState(today.getMonth());
  const [createModal, setCreateModal] = useState(false);
  const [selectedDay, setSelectedDay] = useState(null);

  const from = `${year}-${pad(month + 1)}-01`;
  const to = `${year}-${pad(month + 1)}-${new Date(year, month + 1, 0).getDate()}`;

  const { data, isLoading } = useQuery({
    queryKey: ['calendar-events', year, month],
    queryFn: () => calendarApi.getByRange(from, to),
  });

  const createMutation = useMutation({
    mutationFn: calendarApi.create,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['calendar-events'] }); toastSuccess('Event created'); setCreateModal(false); reset(); },
    onError: toastError,
  });

  const deleteMutation = useMutation({
    mutationFn: calendarApi.delete,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['calendar-events'] }); toastSuccess('Event deleted'); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const events = data?.data?.data || [];
  const eventMap = {};
  events.forEach((e) => {
    const key = e.eventDate;
    if (!eventMap[key]) eventMap[key] = [];
    eventMap[key].push(e);
  });

  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const firstDay = new Date(year, month, 1).getDay();

  const prevMonth = () => { if (month === 0) { setYear(y => y - 1); setMonth(11); } else setMonth(m => m - 1); setSelectedDay(null); };
  const nextMonth = () => { if (month === 11) { setYear(y => y + 1); setMonth(0); } else setMonth(m => m + 1); setSelectedDay(null); };

  const selectedDateStr = selectedDay ? `${year}-${pad(month + 1)}-${pad(selectedDay)}` : null;
  const selectedEvents = selectedDateStr ? (eventMap[selectedDateStr] || []) : [];

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Calendar</h2>
          <p className="text-sm text-slate-500">Company events, holidays and schedules</p>
        </div>
        <Button onClick={() => setCreateModal(true)}><Plus size={16} /> Add Event</Button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        {/* Calendar Grid */}
        <div className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-5">
          <div className="flex items-center justify-between mb-4">
            <button onClick={prevMonth} className="p-1.5 rounded-lg hover:bg-slate-100 transition-colors">
              <ChevronLeft size={18} className="text-slate-500" />
            </button>
            <h3 className="text-base font-semibold text-slate-800">{MONTHS[month]} {year}</h3>
            <button onClick={nextMonth} className="p-1.5 rounded-lg hover:bg-slate-100 transition-colors">
              <ChevronRight size={18} className="text-slate-500" />
            </button>
          </div>

          <div className="grid grid-cols-7 mb-1">
            {DAYS.map((d) => (
              <div key={d} className="text-center text-xs font-semibold text-slate-400 py-1">{d}</div>
            ))}
          </div>

          {isLoading ? (
            <div className="flex justify-center py-10"><Spinner /></div>
          ) : (
            <div className="grid grid-cols-7 gap-1">
              {Array.from({ length: firstDay }).map((_, i) => <div key={`e-${i}`} />)}
              {Array.from({ length: daysInMonth }, (_, i) => i + 1).map((day) => {
                const dateStr = `${year}-${pad(month + 1)}-${pad(day)}`;
                const dayEvents = eventMap[dateStr] || [];
                const isToday = day === today.getDate() && month === today.getMonth() && year === today.getFullYear();
                const isWeekend = [0, 6].includes(new Date(year, month, day).getDay());
                const isSel = selectedDay === day;
                const hasHoliday = dayEvents.some((e) => e.eventType === 'HOLIDAY');

                return (
                  <button key={day} onClick={() => setSelectedDay(isSel ? null : day)}
                    className={`relative min-h-14 flex flex-col items-start p-1 rounded-lg text-xs transition-all border
                      ${isSel ? 'ring-2 ring-indigo-500 border-indigo-200' : 'border-transparent'}
                      ${hasHoliday ? 'bg-red-50' : isWeekend ? 'bg-slate-50' : 'hover:bg-slate-50'}
                    `}>
                    <span className={`w-6 h-6 flex items-center justify-center rounded-full font-medium mb-0.5
                      ${isToday ? 'bg-indigo-600 text-white' : isWeekend ? 'text-slate-400' : 'text-slate-700'}`}>
                      {day}
                    </span>
                    <div className="w-full space-y-0.5">
                      {dayEvents.slice(0, 2).map((e) => (
                        <div key={e.id} className={`text-xs px-1 rounded truncate text-white`}
                          style={{ backgroundColor: e.color || '#6366f1', fontSize: '10px' }}>
                          {e.title}
                        </div>
                      ))}
                      {dayEvents.length > 2 && (
                        <div className="text-xs text-slate-400 px-1">+{dayEvents.length - 2} more</div>
                      )}
                    </div>
                  </button>
                );
              })}
            </div>
          )}

          {/* Legend */}
          <div className="flex flex-wrap gap-3 mt-4 pt-4 border-t border-slate-100">
            {Object.entries(TYPE_COLOR).map(([type, color]) => (
              <div key={type} className="flex items-center gap-1.5 text-xs text-slate-500">
                <Badge label={type.replace('_', ' ')} color={color} />
              </div>
            ))}
          </div>
        </div>

        {/* Day Detail */}
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <h3 className="text-sm font-semibold text-slate-700 mb-4">
            {selectedDay ? `${MONTHS[month]} ${selectedDay}, ${year}` : 'Day Events'}
          </h3>
          {!selectedDay ? (
            <p className="text-sm text-slate-400 text-center py-10">Click a date to view events</p>
          ) : selectedEvents.length === 0 ? (
            <div className="text-center py-10">
              <CalendarDays size={32} className="mx-auto text-slate-200 mb-2" />
              <p className="text-sm text-slate-400">No events on this day</p>
            </div>
          ) : (
            <div className="space-y-3">
              {selectedEvents.map((e) => (
                <div key={e.id} className="border border-slate-200 rounded-lg p-3">
                  <div className="flex items-start justify-between">
                    <div>
                      <p className="text-sm font-semibold text-slate-800">{e.title}</p>
                      <Badge label={e.eventType.replace('_', ' ')} color={TYPE_COLOR[e.eventType] || 'gray'} />
                    </div>
                    <button onClick={() => deleteMutation.mutate(e.id)} className="text-slate-300 hover:text-red-500 transition-colors">
                      ×
                    </button>
                  </div>
                  {e.description && <p className="text-xs text-slate-500 mt-1">{e.description}</p>}
                  {!e.isAllDay && e.startTime && (
                    <p className="text-xs text-slate-400 mt-1">{e.startTime} – {e.endTime}</p>
                  )}
                  {e.eventType === 'MEETING' && e.chatConversationId && (
                    <button
                      onClick={() => navigate(`/chat?conv=${e.chatConversationId}`)}
                      className="mt-2 flex items-center gap-1.5 text-xs text-indigo-600 hover:text-indigo-800 font-medium"
                    >
                      <MessageSquare size={13} /> Open Meeting Chat
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <Modal open={createModal} onClose={() => { setCreateModal(false); reset(); }} title="Add Calendar Event" size="md">
        <form onSubmit={handleSubmit((d) => createMutation.mutate(d))} className="space-y-4">
          <Input label="Title" error={errors.title?.message} {...register('title', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Select label="Event Type" error={errors.eventType?.message} {...register('eventType', { required: 'Required' })}>
              <option value="">Select type</option>
              <option value="HOLIDAY">Holiday</option>
              <option value="COMPANY_EVENT">Company Event</option>
              <option value="BIRTHDAY">Birthday</option>
              <option value="ANNIVERSARY">Anniversary</option>
              <option value="MEETING">Meeting</option>
              <option value="CUSTOM">Custom</option>
            </Select>
            <Input label="Color" type="color" defaultValue="#6366f1" {...register('color')} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Event Date" type="date" error={errors.eventDate?.message} {...register('eventDate', { required: 'Required' })} />
            <Input label="End Date" type="date" {...register('endDate')} />
          </div>
          <label className="flex items-center gap-2 text-sm text-slate-700 cursor-pointer">
            <input type="checkbox" defaultChecked className="rounded" {...register('isAllDay')} />
            All Day Event
          </label>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Description</label>
            <textarea rows={2} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...register('description')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setCreateModal(false); reset(); }}>Cancel</Button>
            <Button type="submit">Add Event</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
