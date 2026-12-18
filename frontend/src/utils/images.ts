// the backend streams the private images from /user/image/<key> and it needs the bearer token,
// so an <img src> cannot call it directly. AuthImage downloads it as a blob (see components/shared/AuthImage)
export const imagePath = (key: string): string => `/user/image/${key.split("/").map(encodeURIComponent).join("/")}`;
