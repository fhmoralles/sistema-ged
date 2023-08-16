const dias_semana = ['DOMINGO', 'SEGUNDA', 'TERCA', 'QUARTA', 'QUINTA', 'SEXTA', 'SABADO'];

export function getDayOfWeek(date: Date) {
  return dias_semana[date.getDay()];
}

export function addMinutes(date: Date, minutes: number) {
  return new Date(date.getTime() + minutes * 60000);
}

export function copyDate(date: Date, hour?: number, minute?: number) {
  const newDate = new Date(date);
  if (hour) {
    newDate.setHours(hour, minute);
  }
  return newDate;
}

export function extractHourMinuteFromString(time: string, sep: string) {
  if (time != null) {
    return time.split(sep).map(Number);
  }
  return [0, 0];
}

export function isSameDate(data1: Date, data2: Date) {
  if (data1.getFullYear() === data2.getFullYear()) {
    if (data1.getMonth() === data2.getMonth()) {
      if (data1.getDate() === data2.getDate()) {
        if (data1.getHours() === data2.getHours()) {
          if (data1.getMinutes() === data2.getMinutes()) {
            return true;
          }
        }
      }
    }
  }
  return false;
}

export function getHoursMinutes(data: Date) {
  return String(data.getHours()).padStart(2, '0') + ':' + String(data.getMinutes()).padEnd(2, '0');
}

export function formatDateToIso(data: Date) {
  return data.toISOString().split('T')[0];
}

export function formatDateToBrFormat(date: Date) {

  const day = date.getDate();
  const month = date.getMonth() + 1;
  const year = date.getFullYear();

  const dayString = day.toString().padStart(2, '0');
  const monthString = month.toString().padStart(2, '0');

  return `${dayString}/${monthString}/${year}`;
}

export function formatIsoToBrDateFormat(dateStr: string)  {

  if (!dateStr) {
    return undefined;
  }

  const parts = dateStr.split('-');
  let date = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
  date = removeDateOffset(date);
  return formatDateToBrFormat(date);
}

export function formatBrFormatToDate(dateStr: string): any {

  if (!dateStr) {
    return undefined;
  }

  const parts = dateStr.split('/');
  return new Date(Number(parts[2]), Number(parts[1]) - 1, Number(parts[0]));
}

export function formatIsoToBrDateTime(dateStr: string): any {

  if (!dateStr) {
    return undefined;
  }

  console.log(dateStr);
  const parts = dateStr.split('T');
  const partsDate = parts[0].split('-');
  const partsTime = parts[1].split('.');
  //return new Date(Number(parts[2]), Number(parts[1]) - 1, Number(parts[0]));
  return partsDate[2] + '/' + partsDate[1] + '/' + partsDate[0] + ' ' + partsTime[0];
}

export function removeDateOffset(data: Date) {
  data.setTime(data.getTime() + data.getTimezoneOffset() * 60 * 1000);
  return data;
}

export function createDateWithoutBars(data: string) {
  if (!data || data.length !== 8) {
    return null;
  }

  const dataFormatada = data.slice(2, 4) + '/' + data.slice(0, 2) + '/' + data.slice(4);
  return new Date(dataFormatada);

}
