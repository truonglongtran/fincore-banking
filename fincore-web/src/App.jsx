import { useState, useEffect } from 'react';
import axiosClient from './api/axiosClient';

function App() {
  const [token, setToken] = useState(localStorage.getItem('accessToken') || '');
  const [username, setUsername] = useState('hoangnam');
  const [password, setPassword] = useState('Password123');
  const [accounts, setAccounts] = useState([]);
  const [selectedAccount, setSelectedAccount] = useState('190111222');
  const [transactions, setTransactions] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);
  const [transfer, setTransfer] = useState({
    fromAccount: '190111222',
    toAccount: '190333444',
    amount: 50000,
    description: 'Chuyen tien tu React',
  });
  const [message, setMessage] = useState({ text: '', type: 'info' });

  const showMessage = (text, type = 'success') => setMessage({ text, type });

  const handleLogin = async (e) => {
    e.preventDefault();
    try {
      const res = await axiosClient.post('/auth/login', { username, password });
      const accessToken = res.data.data.accessToken;
      localStorage.setItem('accessToken', accessToken);
      setToken(accessToken);
      showMessage('Đăng nhập thành công!');
    } catch (err) {
      showMessage('Đăng nhập thất bại: ' + (err.response?.data?.message || err.message), 'error');
    }
  };

  const fetchAccounts = async () => {
    try {
      const res = await axiosClient.get('/accounts');
      const list = res.data.data || [];
      setAccounts(list);
      if (list.length > 0 && !selectedAccount) {
        setSelectedAccount(list[0].accountNumber);
      }
    } catch (err) {
      showMessage('Lỗi tải tài khoản: ' + (err.response?.status || err.message), 'error');
    }
  };

  const fetchTransactions = async (accNum, pageNum = 0) => {
    if (!accNum) return;
    try {
      const res = await axiosClient.get(`/accounts/${accNum}/transactions`, {
        params: { page: pageNum, size: 5 },
      });
      const pageData = res.data.data;
      setTransactions(pageData?.content || []);
      setTotalPages(pageData?.totalPages || 0);
      setPage(pageNum);
    } catch (err) {
      console.error('Lỗi tải lịch sử giao dịch:', err);
    }
  };

  useEffect(() => {
    if (token) {
      fetchAccounts();
      fetchTransactions(selectedAccount, 0);
    }
  }, [token, selectedAccount]);

  const handleTransfer = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await axiosClient.post('/transfers', transfer, {
        headers: { 'X-Idempotency-Key': 'WEB-' + Date.now() },
      });
      showMessage('Chuyển tiền thành công! Mã GD: ' + res.data.data.transactionId, 'success');
      await fetchAccounts();
      await fetchTransactions(selectedAccount, 0);
    } catch (err) {
      const status = err.response?.status;
      const msg = err.response?.data?.message || err.message;
      if (status === 429) {
        showMessage('Bạn thao tác quá nhanh (429 Too Many Requests). Vui lòng đợi 1 phút!', 'error');
      } else {
        showMessage('Lỗi chuyển tiền: ' + msg, 'error');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = async () => {
    try {
      await axiosClient.post('/auth/logout');
    } catch (_) {}
    localStorage.removeItem('accessToken');
    setToken('');
    setAccounts([]);
    setTransactions([]);
    showMessage('Đã đăng xuất và vô hiệu hóa Token!', 'info');
  };

  if (!token) {
    return (
      <div style={{ maxWidth: 400, margin: '80px auto', fontFamily: 'sans-serif', padding: 24, border: '1px solid #ddd', borderRadius: 8 }}>
        <h2>FinCore Banking — Đăng nhập</h2>
        <form onSubmit={handleLogin} style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="Username" style={{ padding: 8 }} />
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Password" style={{ padding: 8 }} />
          <button type="submit" style={{ padding: 10, cursor: 'pointer' }}>Đăng nhập</button>
        </form>
        {message.text && (
          <p style={{ color: message.type === 'error' ? '#d32f2f' : '#2e7d32', marginTop: 12 }}>{message.text}</p>
        )}
      </div>
    );
  }

  return (
    <div style={{ maxWidth: 850, margin: '40px auto', fontFamily: 'sans-serif', padding: '0 16px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #eee', paddingBottom: 12 }}>
        <h2 style={{ margin: 0 }}>FinCore Dashboard</h2>
        <button onClick={handleLogout} style={{ padding: '6px 14px', cursor: 'pointer' }}>Đăng xuất</button>
      </div>

      {message.text && (
        <div style={{
          marginTop: 14,
          padding: 10,
          borderRadius: 6,
          background: message.type === 'error' ? '#ffebee' : '#e8f5e9',
          color: message.type === 'error' ? '#c62828' : '#2e7d32',
        }}>
          {message.text}
        </div>
      )}

      <h3>Danh sách tài khoản</h3>
      <ul>
        {accounts.map((acc) => (
          <li key={acc.accountNumber} style={{ marginBottom: 6 }}>
            <button
              onClick={() => setSelectedAccount(acc.accountNumber)}
              style={{
                cursor: 'pointer',
                fontWeight: selectedAccount === acc.accountNumber ? 'bold' : 'normal',
                marginRight: 8,
              }}
            >
              Xem lịch sử
            </button>
            <b>{acc.accountNumber}</b> ({acc.accountType}) — Số dư:{' '}
            <b>{Number(acc.balance).toLocaleString()} VND</b>
          </li>
        ))}
      </ul>

      <h3>Chuyển tiền nhanh</h3>
      <form onSubmit={handleTransfer} style={{ display: 'flex', flexDirection: 'column', gap: 8, maxWidth: 380 }}>
        <input value={transfer.fromAccount} onChange={(e) => setTransfer({ ...transfer, fromAccount: e.target.value })} placeholder="Tài khoản nguồn" style={{ padding: 7 }} />
        <input value={transfer.toAccount} onChange={(e) => setTransfer({ ...transfer, toAccount: e.target.value })} placeholder="Tài khoản đích" style={{ padding: 7 }} />
        <input type="number" value={transfer.amount} onChange={(e) => setTransfer({ ...transfer, amount: Number(e.target.value) })} placeholder="Số tiền" style={{ padding: 7 }} />
        <input value={transfer.description} onChange={(e) => setTransfer({ ...transfer, description: e.target.value })} placeholder="Nội dung" style={{ padding: 7 }} />
        <button type="submit" disabled={loading} style={{ padding: 9, cursor: loading ? 'wait' : 'pointer' }}>
          {loading ? 'Đang xử lý...' : 'Chuyển tiền'}
        </button>
      </form>

      <h3 style={{ marginTop: 32 }}>Lịch sử giao dịch — Tài khoản {selectedAccount}</h3>
      {transactions.length === 0 ? (
        <p>Chưa có giao dịch nào.</p>
      ) : (
        <>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
            <thead>
              <tr style={{ background: '#f5f5f5', textAlign: 'left' }}>
                <th style={{ padding: 8, border: '1px solid #ddd' }}>Mã GD</th>
                <th style={{ padding: 8, border: '1px solid #ddd' }}>Từ</th>
                <th style={{ padding: 8, border: '1px solid #ddd' }}>Đến</th>
                <th style={{ padding: 8, border: '1px solid #ddd' }}>Số tiền</th>
                <th style={{ padding: 8, border: '1px solid #ddd' }}>Nội dung</th>
                <th style={{ padding: 8, border: '1px solid #ddd' }}>Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((tx) => (
                <tr key={tx.transactionId}>
                  <td style={{ padding: 8, border: '1px solid #ddd' }}>{tx.transactionId}</td>
                  <td style={{ padding: 8, border: '1px solid #ddd' }}>{tx.fromAccount}</td>
                  <td style={{ padding: 8, border: '1px solid #ddd' }}>{tx.toAccount}</td>
                  <td style={{ padding: 8, border: '1px solid #ddd', textAlign: 'right' }}>
                    {Number(tx.amount).toLocaleString()} VND
                  </td>
                  <td style={{ padding: 8, border: '1px solid #ddd' }}>{tx.description}</td>
                  <td style={{ padding: 8, border: '1px solid #ddd' }}>{tx.status}</td>
                </tr>
              ))}
            </tbody>
          </table>

          <div style={{ marginTop: 12, display: 'flex', gap: 10, alignItems: 'center' }}>
            <button disabled={page <= 0} onClick={() => fetchTransactions(selectedAccount, page - 1)}>
              Trang trước
            </button>
            <span>Trang {page + 1} / {Math.max(totalPages, 1)}</span>
            <button disabled={page + 1 >= totalPages} onClick={() => fetchTransactions(selectedAccount, page + 1)}>
              Trang sau
            </button>
          </div>
        </>
      )}
    </div>
  );
}

export default App;