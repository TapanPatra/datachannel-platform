
import axios from "axios";

const api = axios.create({
  baseURL:
    import.meta.env.VITE_API_BASE_URL ||
    "http://localhost:8080/api/v1",
  headers: {
    "Content-Type": "application/json"
  }
});

// Users
export const getUsers = () =>
  api.get("/users");

export const getUserById = (userId) =>
  api.get(`/users/${userId}`);

export const createUser = (data) =>
  api.post("/users", data);

// Channels
export const getChannels = () =>
  api.get("/channels");

export const addChannel = (data) =>
  api.post("/channels", data);

// Publisher and Subscriber permissions
export const assignPublisher = (channelId, data) =>
  api.post(`/channels/${channelId}/publishers`, data);

export const assignSubscriber = (channelId, data) =>
  api.post(`/channels/${channelId}/subscribers`, data);

// Publications
export const publishData = (channelId, data) =>
  api.post(`/channels/${channelId}/publications`, data);

export const getPublications = (channelId, params = {}) =>
  api.get(`/channels/${channelId}/publications`, { params });

export const getPublication = (publicationId) =>
  api.get(`/publications/${publicationId}`);

export const downloadPublication = (publicationId) =>
  api.get(`/publications/${publicationId}/data`);

export default api;
