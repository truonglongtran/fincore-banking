import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import accountApi from "../api/accountApi";
import { formatCurrency, formatDate } from "../utils/format";
const AccountDetailPage = () => {
  const { id } = useParams();
  const [account, setAccount] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadDetail = async () => {
      try {
        setLoading(true);
        setError("");
        const [accRes, txRes] = await Promise.all([
          accountApi.getAccountById(id),
          accountApi.getTransactions(id),
        ]);

        // Bóc data từ wrapper ApiResponse của Backend
        const accData = accRes?.data ?? accRes;
        const txList = Array.isArray(txRes?.data)
          ? txRes.data
          : Array.isArray(txRes)
          ? txRes
          : [];

        setAccount(accData);
        setTransactions(txList);
      } catch (err) {
        setError("Không thể tải chi tiết tài khoản hoặc lịch sử giao dịch.");
      } finally {
        setLoading(false);
      }
    };

    loadDetail();
  }, [id]);

  if (loading) return <p className="p-6 text-gray-500">Đang tải chi tiết...</p>;

  return (
    <div className="min-h-screen bg-gray-100 p-6">
      <div className="max-w-4xl mx-auto flex flex-col gap-6">
        <Link to="/dashboard" className="text-sm text-blue-600 hover:underline">
          ← Quay lại Dashboard
        </Link>

        {error && <p className="text-red-500 text-sm">{error}</p>}

        {account && (
          <div className="bg-white p-6 rounded-xl shadow">
            <p className="text-sm text-gray-500">
              STK: {account.accountNumber ?? id}
            </p>
            <p className="text-3xl font-bold text-gray-900 mt-1">
                {formatCurrency(account.balance)}
            </p>
          </div>
        )}

        <div className="overflow-x-auto bg-white rounded-xl shadow">
          <table className="w-full text-left border-collapse">
            <thead className="bg-gray-50 border-b text-sm text-gray-600">
              <tr>
                <th className="p-4">Loại</th>
                <th className="p-4">Số tiền</th>
                <th className="p-4">Nội dung</th>
                <th className="p-4">Trạng thái</th>
              </tr>
            </thead>
            <tbody className="divide-y text-sm">
              {Array.isArray(transactions) &&
                transactions.map((tx, idx) => (
                  <tr key={tx.id ?? tx.transactionId ?? idx}>
                    <td className="p-4 font-medium">{tx.type ?? "-"}</td>
                    <td className="p-4">
                        {formatCurrency(tx.amount ?? 0)}
                    </td>
                    <td className="p-4 text-gray-500">{tx.description ?? "-"}</td>
                    <td className="p-4">{tx.status ?? "-"}</td>
                  </tr>
                ))}
              {(!Array.isArray(transactions) || transactions.length === 0) && (
                <tr>
                  <td colSpan="4" className="p-6 text-center text-gray-400">
                    Chưa có giao dịch nào.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default AccountDetailPage;
