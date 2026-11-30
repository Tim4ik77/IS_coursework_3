import { useState, useEffect } from 'react';
import './App.css';

const API_BASE = 'http://localhost:8080/api';

function App() {
  const [activeTab, setActiveTab] = useState('patients');
  const [patients, setPatients] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [specialties, setSpecialties] = useState([]);

  const [patientForm, setPatientForm] = useState({
    login: '',
    passwordHash: 'DEMO_PASSWORD_HASH_PLACEHOLDER',
    fullName: '',
    birthDate: '',
    omsNumber: ''
  });

  const [bookingForm, setBookingForm] = useState({
    patientId: '',
    slotId: '',
    bookingType: 'self',
    actorUserId: '1',
    careActionId: ''
  });

  const [message, setMessage] = useState('');

  useEffect(() => {
    fetchPatients();
    fetchDoctors();
    fetchAppointments();
    fetchSpecialties();
  }, []);

  const fetchPatients = async () => {
    try {
      const res = await fetch(`${API_BASE}/patients`);
      if (res.ok) setPatients(await res.json());
    } catch (e) {
      console.error(e);
    }
  };

  const fetchDoctors = async () => {
    try {
      const res = await fetch(`${API_BASE}/doctors`);
      if (res.ok) setDoctors(await res.json());
    } catch (e) {
      console.error(e);
    }
  };

  const fetchAppointments = async () => {
    try {
      const res = await fetch(`${API_BASE}/appointments`);
      if (res.ok) setAppointments(await res.json());
    } catch (e) {
      console.error(e);
    }
  };

  const fetchSpecialties = async () => {
    try {
      const res = await fetch(`${API_BASE}/specialties`);
      if (res.ok) setSpecialties(await res.json());
    } catch (e) {
      console.error(e);
    }
  };

  const handleRegisterPatient = async (e) => {
    e.preventDefault();
    setMessage('');
    try {
      const res = await fetch(`${API_BASE}/patients`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(patientForm)
      });
      const data = await res.json();
      if (res.ok && data.success) {
        setMessage(`Пациент успешно зарегистрирован (ID: ${data.patientId})`);
        setPatientForm({ login: '', passwordHash: 'DEMO_PASSWORD_HASH_PLACEHOLDER', fullName: '', birthDate: '', omsNumber: '' });
        fetchPatients();
      } else {
        setMessage(`Ошибка: ${data.error || 'Не удалось зарегистрировать'}`);
      }
    } catch (e) {
      setMessage(`Ошибка сети: ${e.message}`);
    }
  };

  const handleBookAppointment = async (e) => {
    e.preventDefault();
    setMessage('');
    try {
      const payload = {
        patientId: Number(bookingForm.patientId),
        slotId: Number(bookingForm.slotId),
        bookingType: bookingForm.bookingType,
        actorUserId: Number(bookingForm.actorUserId),
        careActionId: bookingForm.careActionId ? Number(bookingForm.careActionId) : null,
        held: false
      };

      const res = await fetch(`${API_BASE}/appointments`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      const data = await res.json();
      if (res.ok && data.success) {
        setMessage(`Запись успешно создана через PL/pgSQL (ID: ${data.appointmentId})`);
        fetchAppointments();
      } else {
        setMessage(`Ошибка бронирования: ${data.error || 'Не удалось записаться'}`);
      }
    } catch (e) {
      setMessage(`Ошибка сети: ${e.message}`);
    }
  };

  const handleCancelAppointment = async (id) => {
    try {
      const res = await fetch(`${API_BASE}/appointments/${id}/cancel`, {
        method: 'PUT'
      });
      const data = await res.json();
      if (res.ok && data.success) {
        setMessage(`Запись ${id} успешно отменена в PostgreSQL`);
        fetchAppointments();
      } else {
        setMessage(`Ошибка отмены: ${data.error || 'Не удалось отменить'}`);
      }
    } catch (e) {
      setMessage(`Ошибка сети: ${e.message}`);
    }
  };

  return (
    <div style={{ padding: '24px', fontFamily: 'system-ui, -apple-system, sans-serif', maxWidth: '1000px', margin: '0 auto', color: '#1a1a1a' }}>
      <header style={{ marginBottom: '24px', borderBottom: '1px solid #e0e0e0', paddingBottom: '16px' }}>
        <h1 style={{ margin: 0, fontSize: '24px', fontWeight: '600' }}>МИС Поликлиника — Клиентская часть</h1>
        <p style={{ margin: '4px 0 0 0', color: '#666' }}>Информационная система поликлиники с динамическими очередями и квотами</p>
      </header>
      
      <nav style={{ display: 'flex', gap: '8px', marginBottom: '24px' }}>
        {[
          { id: 'patients', label: 'Пациенты' },
          { id: 'booking', label: 'Запись на приём' },
          { id: 'appointments', label: 'Список приёмов' },
          { id: 'doctors', label: 'Врачи и специальности' }
        ].map(tab => (
          <button
            key={tab.id}
            onClick={() => { setActiveTab(tab.id); setMessage(''); }}
            style={{
              padding: '8px 16px',
              borderRadius: '6px',
              border: '1px solid',
              borderColor: activeTab === tab.id ? '#1976d2' : '#ccc',
              background: activeTab === tab.id ? '#1976d2' : '#fff',
              color: activeTab === tab.id ? '#fff' : '#333',
              cursor: 'pointer',
              fontWeight: '500'
            }}
          >
            {tab.label}
          </button>
        ))}
      </nav>

      {message && (
        <div style={{
          padding: '12px 16px',
          background: message.startsWith('Ошибка') ? '#ffebee' : '#e8f5e9',
          color: message.startsWith('Ошибка') ? '#c62828' : '#2e7d32',
          borderRadius: '6px',
          marginBottom: '20px',
          fontSize: '14px'
        }}>
          {message}
        </div>
      )}

      {activeTab === 'patients' && (
        <div style={{ display: 'grid', gridTemplateColumns: '350px 1fr', gap: '32px' }}>
          <div>
            <h2 style={{ fontSize: '18px', marginTop: 0 }}>Регистрация пациента</h2>
            <form onSubmit={handleRegisterPatient} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <input
                placeholder="Логин"
                value={patientForm.login}
                onChange={e => setPatientForm({...patientForm, login: e.target.value})}
                required
                style={{ padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              />
              <input
                placeholder="ФИО пациента"
                value={patientForm.fullName}
                onChange={e => setPatientForm({...patientForm, fullName: e.target.value})}
                required
                style={{ padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              />
              <input
                type="date"
                placeholder="Дата рождения"
                value={patientForm.birthDate}
                onChange={e => setPatientForm({...patientForm, birthDate: e.target.value})}
                required
                style={{ padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              />
              <input
                placeholder="Полис ОМС (16 цифр)"
                value={patientForm.omsNumber}
                onChange={e => setPatientForm({...patientForm, omsNumber: e.target.value})}
                required
                style={{ padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              />
              <button
                type="submit"
                style={{ padding: '10px', background: '#1976d2', color: '#fff', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: '500' }}
              >
                Зарегистрировать (PL/pgSQL)
              </button>
            </form>
          </div>

          <div>
            <h2 style={{ fontSize: '18px', marginTop: 0 }}>Зарегистрированные пациенты</h2>
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '14px' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #ddd' }}>
                  <th style={{ padding: '8px' }}>ID</th>
                  <th style={{ padding: '8px' }}>ФИО</th>
                  <th style={{ padding: '8px' }}>Дата рождения</th>
                  <th style={{ padding: '8px' }}>Полис ОМС</th>
                </tr>
              </thead>
              <tbody>
                {patients.map(p => (
                  <tr key={p.id} style={{ borderBottom: '1px solid #eee' }}>
                    <td style={{ padding: '8px' }}>{p.id}</td>
                    <td style={{ padding: '8px' }}>{p.fullName || `${p.lastName || ''} ${p.firstName || ''}`}</td>
                    <td style={{ padding: '8px' }}>{p.birthDate}</td>
                    <td style={{ padding: '8px' }}>{p.omsNumber || p.omsPolicy}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {activeTab === 'booking' && (
        <div style={{ maxWidth: '500px' }}>
          <h2 style={{ fontSize: '18px', marginTop: 0 }}>Оформление записи к врачу</h2>
          <form onSubmit={handleBookAppointment} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
            <div>
              <label style={{ display: 'block', fontSize: '13px', marginBottom: '4px', color: '#555' }}>ID пациента</label>
              <input
                type="number"
                placeholder="Например, 1"
                value={bookingForm.patientId}
                onChange={e => setBookingForm({...bookingForm, patientId: e.target.value})}
                required
                style={{ width: '100%', padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '13px', marginBottom: '4px', color: '#555' }}>ID слота расписания</label>
              <input
                type="number"
                placeholder="Например, 1"
                value={bookingForm.slotId}
                onChange={e => setBookingForm({...bookingForm, slotId: e.target.value})}
                required
                style={{ width: '100%', padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '13px', marginBottom: '4px', color: '#555' }}>Тип бронирования</label>
              <select
                value={bookingForm.bookingType}
                onChange={e => setBookingForm({...bookingForm, bookingType: e.target.value})}
                style={{ width: '100%', padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              >
                <option value="self">Самостоятельная запись (self)</option>
                <option value="referral">По направлению (referral)</option>
                <option value="followup">Повторный приём (followup)</option>
              </select>
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '13px', marginBottom: '4px', color: '#555' }}>ID пользователя (инициатор записи)</label>
              <input
                type="number"
                value={bookingForm.actorUserId}
                onChange={e => setBookingForm({...bookingForm, actorUserId: e.target.value})}
                required
                style={{ width: '100%', padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
              />
            </div>
            {bookingForm.bookingType !== 'self' && (
              <div>
                <label style={{ display: 'block', fontSize: '13px', marginBottom: '4px', color: '#555' }}>ID назначения / направления (care_action_id)</label>
                <input
                  type="number"
                  placeholder="ID направления"
                  value={bookingForm.careActionId}
                  onChange={e => setBookingForm({...bookingForm, careActionId: e.target.value})}
                  required
                  style={{ width: '100%', padding: '8px 12px', borderRadius: '4px', border: '1px solid #ccc' }}
                />
              </div>
            )}
            <button
              type="submit"
              style={{ padding: '10px', background: '#2e7d32', color: '#fff', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: '500' }}
            >
              Забронировать слот (clinic.book_appointment)
            </button>
          </form>
        </div>
      )}

      {activeTab === 'appointments' && (
        <div>
          <h2 style={{ fontSize: '18px', marginTop: 0 }}>Текущие записи на приём</h2>
          <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '14px' }}>
            <thead>
              <tr style={{ borderBottom: '2px solid #ddd' }}>
                <th style={{ padding: '8px' }}>ID</th>
                <th style={{ padding: '8px' }}>ID Пациента</th>
                <th style={{ padding: '8px' }}>ID Слота</th>
                <th style={{ padding: '8px' }}>Тип записи</th>
                <th style={{ padding: '8px' }}>Статус</th>
                <th style={{ padding: '8px' }}>Действия</th>
              </tr>
            </thead>
            <tbody>
              {appointments.map(a => (
                <tr key={a.id} style={{ borderBottom: '1px solid #eee' }}>
                  <td style={{ padding: '8px' }}>{a.id}</td>
                  <td style={{ padding: '8px' }}>{a.patientId}</td>
                  <td style={{ padding: '8px' }}>{a.slotId}</td>
                  <td style={{ padding: '8px' }}>{a.bookingType || a.appointmentType}</td>
                  <td style={{ padding: '8px' }}>
                    <span style={{
                      padding: '2px 8px',
                      borderRadius: '12px',
                      fontSize: '12px',
                      background: a.status === 'cancelled' ? '#ffebee' : '#e8f5e9',
                      color: a.status === 'cancelled' ? '#c62828' : '#2e7d32'
                    }}>
                      {a.status}
                    </span>
                  </td>
                  <td style={{ padding: '8px' }}>
                    {a.status !== 'cancelled' && a.status !== 'Отменён' && (
                      <button
                        onClick={() => handleCancelAppointment(a.id)}
                        style={{ padding: '4px 8px', background: '#d32f2f', color: '#fff', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '12px' }}
                      >
                        Отменить
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {activeTab === 'doctors' && (
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '32px' }}>
          <div>
            <h2 style={{ fontSize: '18px', marginTop: 0 }}>Врачи поликлиники</h2>
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '14px' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #ddd' }}>
                  <th style={{ padding: '8px' }}>ID</th>
                  <th style={{ padding: '8px' }}>ФИО врача</th>
                </tr>
              </thead>
              <tbody>
                {doctors.map(d => (
                  <tr key={d.id} style={{ borderBottom: '1px solid #eee' }}>
                    <td style={{ padding: '8px' }}>{d.id}</td>
                    <td style={{ padding: '8px' }}>{d.fullName || `${d.lastName || ''} ${d.firstName || ''}`}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div>
            <h2 style={{ fontSize: '18px', marginTop: 0 }}>Медицинские специальности</h2>
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '14px' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #ddd' }}>
                  <th style={{ padding: '8px' }}>ID</th>
                  <th style={{ padding: '8px' }}>Название</th>
                  <th style={{ padding: '8px' }}>Самозапись</th>
                </tr>
              </thead>
              <tbody>
                {specialties.map(s => (
                  <tr key={s.id} style={{ borderBottom: '1px solid #eee' }}>
                    <td style={{ padding: '8px' }}>{s.id}</td>
                    <td style={{ padding: '8px' }}>{s.name}</td>
                    <td style={{ padding: '8px' }}>{s.selfBookingAllowed ? 'Разрешена' : 'Только по направлению'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
