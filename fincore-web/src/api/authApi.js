import axiosClient from "./axiosClient";

const authApi = {
  login: (credentials) => axiosClient.post("/auth/login", credentials),
  register: (payload) => axiosClient.post("/auth/register", payload),
  getProfile: () => axiosClient.get("/auth/me"),
};

export default authApi;
