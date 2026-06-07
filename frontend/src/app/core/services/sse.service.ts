import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface SseCompleteEvent {
  sessionCompleted: boolean;
}

export interface SseEvent {
  chunk?: string;
  complete?: SseCompleteEvent;
}

@Injectable({ providedIn: 'root' })
export class SseService {

  post<T>(url: string, body: T): Observable<SseEvent> {
    return new Observable(observer => {
      fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
      }).then(response => {
        const reader = response.body!.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        let eventName = '';

        const read = (): void => {
          reader.read().then(({ done, value }) => {
            if (done) {
              observer.complete();
              return;
            }

            buffer += decoder.decode(value, { stream: true });
            const lines = buffer.split('\n');
            buffer = lines.pop() ?? '';

            for (const line of lines) {
              if (line.startsWith('event:')) {
                eventName = line.substring(6).trim();
              } else if (line.startsWith('data:')) {
                const data = line.substring(5).trim();
                if (!data) continue;
                if (eventName === 'complete') {
                  observer.next({ complete: JSON.parse(data) });
                } else {
                  observer.next({ chunk: data });
                }
              } else if (line === '') {
                eventName = '';
              }
            }
            read();
          }).catch(e => observer.error(e));
        };
        read();
      }).catch(e => observer.error(e));
    });
  }
}
