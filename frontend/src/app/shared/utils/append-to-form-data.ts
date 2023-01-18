export function appendUtf8JsonObject(formData: FormData, key: string, jsonObject: any) {
  formData.append(key, new Blob([JSON.stringify(jsonObject)], {
    type: 'application/json;charset=UTF-8'
  }));
}
