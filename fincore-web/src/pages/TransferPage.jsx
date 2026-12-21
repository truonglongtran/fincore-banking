import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import accountApi from "../api/accountApi";
import { formatCurrency } from "../utils/format";

const TransferPage = () => {
  const [accounts, setAccounts] = useState([]);
  const [fromAccountId, setFromAccountId] = useState("");
  const [toAccountNumber, setToAccountNumber] = useState("");
  const [amount, setAmount] = useState("");
  const [description, setDescription] = useState("");
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState({ type: "", text: "" });

  useEffect(() => {
    const loadAccounts = async () => {
      try {
        const res = await accountApi.getAccounts();
        // Lấy mảng từ res.data (do Backend bọc ApiResponse)
        const list = Array.isArray(res?.data)
          ? res.data
          : Array.isArray(res)
          ? res
          : [];
        setAccounts(list);
        // Trong useEffect: ưu tiên lấy accountNumber làm giá trị mặc định
        if (list.length > 0) {
        setFromAccountId(String(list[0].accountNumber ?? list[0].id));
        }
      } catch (err) {
        setMessage({ type: "error", text: "Không thể tải tài khoản nguồn." });
      }
    };
    loadAccounts();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage({ type: "", text: "" });

    if (Number(amount) <= 0) {
      setMessage({ type: "error", text: "Số tiền phải lớn hơn 0." });
      return;
    }

    setLoading(true);
    try {
      // Trong handleSubmit: gửi đúng tên field Backend yêu cầu
        const res = await accountApi.transfer({
        fromAccount: fromAccountId.trim(),
        toAccount: toAccountNumber.trim(),
        amount: Number(amount),
        description: description.trim(),
        });


      setMessage({
        type: "success",
        text: res?.message ?? "Chuyển tiền thành công!",
      });
      setToAccountNumber("");
      setAmount("");
      setDescription("");
    } catch (err) {
      setMessage({
        type: "error",
        text: err.response?.data?.message ?? "Giao dịch thất bại!",
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-100 p-6">
      <div className="max-w-md mx-auto bg-white p-8 rounded-xl shadow">
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-xl font-bold text-gray-800">Chuyển tiền</h1>
          <Link to="/dashboard" className="text-sm text-blue-600 hover:underline">
            ← Quay lại
          </Link>
        </div>

        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <label className="flex flex-col gap-1 text-sm text-gray-600">
            Tài khoản nguồn
            <select
              value={fromAccountId}
              onChange={(e) => setFromAccountId(e.target.value)}
              className="border p-2.5 rounded-lg text-gray-900"
              required
            >
              {Array.isArray(accounts) &&
                accounts.map((acc) => {
                  const val = acc.accountNumber ?? acc.id;
                  return (
                    <option key={val} value={val}>
                      {acc.accountNumber ?? acc.id} (
                      ({formatCurrency(acc.balance)}))

                    </option>
                  );
                })}
            </select>
          </label>

          <input
            type="text"
            placeholder="Số tài khoản nhận"
            value={toAccountNumber}
            onChange={(e) => setToAccountNumber(e.target.value)}
            className="border p-2.5 rounded-lg"
            required
          />

          <input
            type="number"
            placeholder="Số tiền (VND)"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            className="border p-2.5 rounded-lg"
            required
          />

          <input
            type="text"
            placeholder="Nội dung chuyển tiền"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            className="border p-2.5 rounded-lg"
          />

          {message.text && (
            <p
              className={`text-sm ${
                message.type === "success" ? "text-green-600" : "text-red-500"
              }`}
            >
              {message.text}
            </p>
          )}

          <button
            type="submit"
            disabled={loading}
            className="bg-blue-600 text-white py-2.5 rounded-lg font-medium hover:bg-blue-700 disabled:opacity-50"
          >
            {loading ? "Đang xử lý..." : "Xác nhận chuyển tiền"}
          </button>
        </form>
      </div>
    </div>
  );
};

export default TransferPage;
