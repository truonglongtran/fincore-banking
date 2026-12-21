import axiosClient from "./axiosClient";

const accountApi = {
  getAccounts: () => axiosClient.get("/accounts"),
  getAccountById: (id) => axiosClient.get(`/accounts/${id}`),
  getTransactions: (accountId) =>
    axiosClient.get(`/accounts/${accountId}/transactions`),
  transfer: (payload) => axiosClient.post("/transfers", payload),
};

export default accountApi;
