import { Link } from "react-router-dom";
import { formatCurrency } from "../utils/format";

const AccountCard = ({ account }) => {
  const accountKey = account.id ?? account.accountNumber;
  const accountLabel = account.accountType ?? account.type ?? "Tài khoản thanh toán";
  const statusLabel =
    account.status ?? (account.isLocked ? "LOCKED" : "ACTIVE");

  return (
    <Link
      to={`/accounts/${accountKey}`}
      className="bg-white p-6 rounded-xl shadow hover:shadow-md transition flex flex-col gap-3 border border-gray-100"
    >
      <div className="flex justify-between items-center">
        <span className="text-sm font-medium text-gray-500">
          {accountLabel}
        </span>
        <span
          className={`text-xs px-2 py-1 rounded-full font-medium ${
            statusLabel === "LOCKED"
              ? "bg-red-50 text-red-600"
              : "bg-blue-50 text-blue-600"
          }`}
        >
          {statusLabel}
        </span>
      </div>

      <p className="text-2xl font-bold text-gray-900">
        {formatCurrency(account.balance)}
      </p>

      <p className="text-sm text-gray-400 tracking-wider">
        STK: {account.accountNumber}
      </p>
    </Link>
  );
};

export default AccountCard;
