import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, forkJoin } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DataLoaderService {
  private apiUrl = 'http://localhost:8080/mediation-service/api/mediation';

  constructor(private http: HttpClient) {}

  loadSampleData(): Observable<any> {
    const configs = [
      { name: 'Default CDR Configuration', entityId: 1, orderValue: 1, pluggableTaskId: 1 },
      { name: 'Premium CDR Configuration', entityId: 1, orderValue: 2, pluggableTaskId: 1 },
      { name: 'International CDR Configuration', entityId: 1, orderValue: 3, pluggableTaskId: 1 }
    ];

    const requests = configs.map(config => 
      this.http.post(`${this.apiUrl}/config`, config)
    );

    return forkJoin(requests);
  }

  loadSampleProcesses(): Observable<any> {
    const now = new Date();
    const processes = [
      {
        configurationId: 1,
        startDatetime: new Date(now.getTime() - 2 * 24 * 60 * 60 * 1000).toISOString(),
        endDatetime: new Date(now.getTime() - 2 * 24 * 60 * 60 * 1000 + 5 * 60 * 1000).toISOString(),
        ordersAffected: 150,
        recordsProcessed: 1500
      },
      {
        configurationId: 1,
        startDatetime: new Date(now.getTime() - 24 * 60 * 60 * 1000).toISOString(),
        endDatetime: new Date(now.getTime() - 24 * 60 * 60 * 1000 + 3 * 60 * 1000).toISOString(),
        ordersAffected: 200,
        recordsProcessed: 2000
      },
      {
        configurationId: 2,
        startDatetime: new Date(now.getTime() - 12 * 60 * 60 * 1000).toISOString(),
        endDatetime: new Date(now.getTime() - 12 * 60 * 60 * 1000 + 10 * 60 * 1000).toISOString(),
        ordersAffected: 75,
        recordsProcessed: 750
      },
      {
        configurationId: 1,
        startDatetime: new Date(now.getTime() - 6 * 60 * 60 * 1000).toISOString(),
        endDatetime: new Date(now.getTime() - 6 * 60 * 60 * 1000 + 7 * 60 * 1000).toISOString(),
        ordersAffected: 300,
        recordsProcessed: 3000
      },
      {
        configurationId: 3,
        startDatetime: new Date(now.getTime() - 2 * 60 * 60 * 1000).toISOString(),
        endDatetime: new Date(now.getTime() - 2 * 60 * 60 * 1000 + 4 * 60 * 1000).toISOString(),
        ordersAffected: 50,
        recordsProcessed: 500
      }
    ];

    const requests = processes.map(process => 
      this.http.post(`${this.apiUrl}/process`, process)
    );

    return forkJoin(requests);
  }
}
