
import axios from "axios";

const api = axios.create({
  baseURL: "https://devpilot-backend-b22u.onrender.com",
  withCredentials: true,
});

export default api;
