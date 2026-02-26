import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface MediationProcess {
  id?: number;
  configurationId: number;
  configurationName?: string;
  startDatetime?: string;
  endDatetime?: string;
  ordersAffected?: number;
  recordsProcessed?: number;
  errorsCount?: number;
  status?: string;
  doneBillable?: number;
  doneNotBillable?: number;
  errorsDetected?: number;
  errorsDeclared?: number;
  pluginDescription?: string;
  readerPlugin?: string;
  processorPlugin?: string;
}

export interface MediationConfiguration {
  id?: number;
  entityId: number;
  name: string;
  orderValue?: number;
  pluggableTaskId?: number;
  pluginDescription?: string;
  createDatetime?: string;
  versionNum?: number;
  readerPlugin?: string;
  processorPlugin?: string;
}

export interface MediationRecord {
  id?: number;
  processId: number;
  idKey?: string;
  recordStatus?: string;
  statusId?: number;
  billableItemId?: number;
  orderId?: number;
  eventDate?: string;
  quantity?: number;
  description?: string;
  errorCode?: string;
  errorMessage?: string;
  startDatetime?: string;
  statusDescription?: string;
}


export interface MediationProcessSearchCriteria {
  id?: number;
  configurationId?: number;
  startDateFrom?: string;
  startDateTo?: string;
  endDateFrom?: string;
  endDateTo?: string;
  ordersAffectedMin?: number;
  ordersAffectedMax?: number;
}

export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface UploadOptions {
  validateOnly?: boolean;
  skipDuplicates?: boolean;
  generateReport?: boolean;
}

export interface UploadResponse {
  processId?: number;
  validRecords?: number;
  invalidRecords?: number;
  message?: string;
}

@Injectable({
  providedIn: 'root'
})
export class MediationService {
  private apiUrl = `${environment.apiUrl}/mediation`;

  constructor(private http: HttpClient) {}

  searchProcesses(criteria: MediationProcessSearchCriteria, params?: any): Observable<PagedResponse<MediationProcess>> {
    let httpParams = new HttpParams();
    if (params) {
      Object.keys(params).forEach(key => {
        if (params[key] !== null && params[key] !== undefined) {
          httpParams = httpParams.set(key, params[key].toString());
        }
      });
    }
    return this.http.post<PagedResponse<MediationProcess>>(`${this.apiUrl}/processes/search`, criteria, { params: httpParams });
  }

  getAllProcesses(params?: any): Observable<PagedResponse<MediationProcess> | MediationProcess[]> {
    let httpParams = new HttpParams();
    if (params) {
      Object.keys(params).forEach(key => {
        if (params[key] !== null && params[key] !== undefined) {
          httpParams = httpParams.set(key, params[key].toString());
        }
      });
    }
    return this.http.get<PagedResponse<MediationProcess> | MediationProcess[]>(`${this.apiUrl}/processes`, { params: httpParams });
  }

  getProcessDetails(processId: number): Observable<MediationProcess> {
    return this.http.get<MediationProcess>(`${this.apiUrl}/process/${processId}`);
  }

  getProcessHistory(configId: number): Observable<MediationProcess[]> {
    return this.http.get<MediationProcess[]>(`${this.apiUrl}/process/history/${configId}`);
  }

  getProcessRecords(processId: number, params?: any): Observable<PagedResponse<MediationRecord>> {
    let httpParams = new HttpParams();
    if (params) {
      Object.keys(params).forEach(key => {
        if (params[key] !== null && params[key] !== undefined) {
          httpParams = httpParams.set(key, params[key].toString());
        }
      });
    }
    return this.http.get<PagedResponse<MediationRecord>>(`${this.apiUrl}/process/${processId}/records`, { params: httpParams });
  }

  downloadProcessReport(processId: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/process/${processId}/report`, { responseType: 'blob' });
  }

  uploadCDRFile(configId: number, file: File, options?: UploadOptions): Observable<UploadResponse> {
    const formData = new FormData();
    formData.append('file', file);
    
    if (options) {
      if (options.validateOnly) formData.append('validateOnly', 'true');
      if (options.skipDuplicates) formData.append('skipDuplicates', 'true');
      if (options.generateReport) formData.append('generateReport', 'true');
    }
    
    return this.http.post<UploadResponse>(`${this.apiUrl}/process/${configId}`, formData);
  }

  processCDR(configId: number, file: File): Observable<MediationProcess> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<MediationProcess>(`${this.apiUrl}/process/${configId}`, formData);
  }

  getAllConfigurations(): Observable<MediationConfiguration[]> {
    return this.http.get<MediationConfiguration[]>(`${this.apiUrl}/configurations`);
  }

  getConfiguration(id: number): Observable<MediationConfiguration> {
    return this.http.get<MediationConfiguration>(`${this.apiUrl}/configuration/${id}`);
  }

  createConfiguration(config: MediationConfiguration): Observable<MediationConfiguration> {
    return this.http.post<MediationConfiguration>(`${this.apiUrl}/configuration`, config);
  }

  updateConfiguration(config: MediationConfiguration): Observable<MediationConfiguration> {
    return this.http.put<MediationConfiguration>(`${this.apiUrl}/configuration/${config.id}`, config);
  }

  deleteConfiguration(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/configuration/${id}`);
  }

  triggerMediation(configId: number): Observable<number> {
    return this.http.post<number>(`${this.apiUrl}/configuration/${configId}/trigger`, null);
  }

  getConfigurations(entityId: number): Observable<MediationConfiguration[]> {
    return this.http.get<MediationConfiguration[]>(`${this.apiUrl}/configurations`, {
      params: { entityId: entityId.toString() }
    });
  }

  createConfiguration_Legacy(name: string, entityId: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/configuration`, null, {
      params: { name, entityId: entityId.toString() }
    });
  }

  getMediationRecordsForInvoice(invoiceId: number): Observable<MediationRecord[]> {
    return this.http.get<MediationRecord[]>(`${this.apiUrl}/invoice/${invoiceId}/records`);
  }

  getMediationRecordsForOrder(orderId: number): Observable<MediationRecord[]> {
    return this.http.get<MediationRecord[]>(`${this.apiUrl}/order/${orderId}/records`);
  }

  getProcessStatistics(processId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/process/${processId}/statistics`);
  }

  getConfigurationStatistics(configId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/configuration/${configId}/statistics`);
  }

  getProcessErrors(processId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/process/${processId}/errors`);
  }

  getErrorStatistics(processId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/process/${processId}/error-stats`);
  }
}