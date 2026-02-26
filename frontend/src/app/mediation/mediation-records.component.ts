import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MediationRecord, MediationService, PagedResponse } from '../services/mediation.service';

@Component({
  selector: 'app-mediation-records',
  templateUrl: './mediation-records.component.html',
  styleUrls: ['./mediation-records.component.css']
})
export class MediationRecordsComponent implements OnInit {
  processId!: number;
  records: MediationRecord[] = [];
  loading = false;
  error: string | null = null;
  
  currentPage = 1;
  pageSize = 20;
  totalCount = 0;
  totalPages = 0;
  
  statusFilter = '';
  dateFilter = '';
  
  Math = Math;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private mediationService: MediationService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.processId = +params['processId'];
      this.loadRecords();
    });
  }

  loadRecords(): void {
    this.loading = true;
    this.error = null;
    
    const params = {
      page: this.currentPage - 1,
      size: this.pageSize,
      status: this.statusFilter,
      date: this.dateFilter
    };
    
    this.mediationService.getProcessRecords(this.processId, params).subscribe({
      next: (response: PagedResponse<MediationRecord>) => {
        this.records = response.content;
        this.totalCount = response.totalElements;
        this.totalPages = response.totalPages;
        this.loading = false;
      },
      error: (err) => {
        this.error = `Failed to load records: ${err.message}`;
        this.loading = false;
      }
    });
  }

  applyFilters(): void {
    this.currentPage = 1;
    this.loadRecords();
  }

  clearFilters(): void {
    this.statusFilter = '';
    this.dateFilter = '';
    this.currentPage = 1;
    this.loadRecords();
  }

  previousPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
      this.loadRecords();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
      this.loadRecords();
    }
  }

  backToProcess(): void {
    this.router.navigate(['/mediation'], { queryParams: { processId: this.processId } });
  }

  viewOrder(orderId: number): void {
    if (orderId) {
      this.router.navigate(['/orders', orderId]);
    }
  }

  getStatusClass(status: string): string {
    switch (status?.toLowerCase()) {
      case 'done_and_billable':
        return 'status-success';
      case 'done_and_not_billable':
        return 'status-info';
      case 'error_detected':
      case 'error_declared':
        return 'status-error';
      default:
        return 'status-default';
    }
  }

  getStatusLabel(status: string): string {
    switch (status?.toLowerCase()) {
      case 'done_and_billable':
        return 'Billable';
      case 'done_and_not_billable':
        return 'Not Billable';
      case 'error_detected':
        return 'Error Detected';
      case 'error_declared':
        return 'Error Declared';
      default:
        return status || 'Unknown';
    }
  }

  trackByRecordId(index: number, record: MediationRecord): number {
    return record.id || index;
  }
}