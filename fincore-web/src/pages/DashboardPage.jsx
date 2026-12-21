import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import accountApi from "../api/accountApi";
import AccountCard from "../components/AccountCard";
import { formatCurrency } from "../utils/format";

const DashboardPage = () => {
  const navigate = useNavigate();
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchAccounts = async () => {
      try {
        setLoading(true);
        const res = await accountApi.getAccounts();
        // Lấy mảng từ res.data (do Backend bọc ApiResponse)
        const list = Array.isArray(res?.data)
          ? res.data
          : Array.isArray(res)
          ? res
          : [];
        setAccounts(list);
      } catch (err) {
        setError("Không thể tải danh sách tài khoản.");
      } finally {
        setLoading(false);
      }
    };

    fetchAccounts();
  }, []);

  // An toàn kể cả khi accounts rỗng
  const totalBalance = Array.isArray(accounts)
    ? accounts.reduce((sum, acc) => sum + Number(acc.balance ?? 0), 0)
    : 0;

  const handleLogout = () => {
    localStorage.removeItem("access_token");
    localStorage.removeItem("refresh_token");
    navigate("/login");
  };

  return (
    <div className="min-h-screen bg-gray-100">
      {/* Navbar */}
      <header className="h-16 px-6 bg-white shadow flex justify-between items-center">
        <span className="font-bold text-xl text-blue-600">FinCore</span>
        <div className="flex items-center gap-3">
          <Link
            to="/transfer"
            className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-medium hover:bg-blue-700"
          >
            Chuyển tiền
          </Link>
          <button
            onClick={handleLogout}
            className="px-4 py-2 bg-red-500 text-white rounded-lg text-sm font-medium hover:bg-red-600"
          >
            Đăng xuất
          </button>
        </div>
      </header>

      <main className="max-w-5xl mx-auto p-6 flex flex-col gap-6">
        {/* Tổng tài sản */}
        <div className="bg-blue-600 text-white p-6 rounded-xl shadow">
          <p className="text-sm text-blue-100">Tổng tài sản</p>
          <p className="text-3xl font-bold mt-1">
            {formatCurrency(totalBalance)}
          </p>
        </div>

        {/* Danh sách tài khoản */}
        <section>
          <h2 className="text-lg font-semibold text-gray-800 mb-4">
            Tài khoản của bạn
          </h2>

          {loading && <p className="text-gray-500">Đang tải dữ liệu...</p>}
          {error && <p className="text-red-500">{error}</p>}

          {!loading && !error && (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {accounts.length > 0 ? (
                accounts.map((acc) => (
                  <AccountCard
                    key={acc.accountNumber ?? acc.id}
                    account={acc}
                  />
                ))
              ) : (
                <p className="text-gray-500">Chưa có tài khoản nào.</p>
              )}
            </div>
          )}
        </section>
      </main>
    </div>
  );
};

export default DashboardPage;