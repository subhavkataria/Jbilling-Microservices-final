import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MediationProcess, MediationConfiguration, MediationService, MediationProcessSearchCriteria } from '../services/mediation.service';
import { DataLoaderService } from '../services/data-loader.service';

// Filter definition interface
interface FilterDef {
  name: string;
  label: string;
  type: 'text' | 'number' | 'date' | 'select';
  visible: boolean;
  value: any;
  options?: { label: string; value: any }[];
  isDefault: boolean;
  expanded?: boolean; // Track if filter is expanded
}

@Component({
  selector: 'app-mediation-list',
  templateUrl: './mediation-list.component.html',
  styleUrls: ['./mediation-list.component.css']
})
export class MediationListComponent implements OnInit {
  processes: MediationProcess[] = [];
  configurations: MediationConfiguration[] = [];
  selectedProcess: MediationProcess | null = null;
  loading = false;
  error: string | null = null;
  
  currentPage = 1;
  pageSize = 10;
  totalCount = 0;
  totalPages = 0;
  
  sortField = 'id';
  sortOrder = 'desc';
  
  // Available filters - matching legacy jBilling
  // In legacy jBilling, filters are expanded by default
  availableFilters: FilterDef[] = [
    { name: 'configuration', label: 'Configuration', type: 'select', visible: true, value: '', isDefault: false, expanded: true, options: [] },
    { name: 'processDate', label: 'Process Date', type: 'date', visible: true, value: '', isDefault: false, expanded: true },
    { name: 'recordsCount', label: 'Records Count', type: 'number', visible: true, value: null, isDefault: false, expanded: true },
    { name: 'ordersAffected', label: 'Orders Affected', type: 'number', visible: false, value: null, isDefault: false, expanded: true },
    { name: 'errorCount', label: 'Error Count', type: 'number', visible: false, value: null, isDefault: false, expanded: true },
    { name: 'runtime', label: 'Runtime', type: 'number', visible: false, value: null, isDefault: false, expanded: true }
  ];
  
  showFilterDropdown = false;
  
  // Legacy filter properties (kept for backward compatibility)
  selectedConfigId: string = '';
  selectedStatus: string = '';
  dateFrom: string = '';
  dateTo: string = '';
  minRecords: number | null = null;
  maxRecords: number | null = null;
  
  // Process Run properties
  runConfigId: string = '';
  validateOnly = false;
  skipDuplicates = true;
  generateReport = true;
  
  Math = Math;

  constructor(
    private mediationService: MediationService,
    private router: Router,
    private dataLoader: DataLoaderService
  ) {}

  ngOnInit(): void {
    this.loadConfigurations();
    this.loadProcesses();
  }

  get visibleFilters(): FilterDef[] {
    return this.availableFilters.filter(f => f.visible);
  }

  get hiddenFilters(): FilterDef[] {
    const hidden = this.availableFilters.filter(f => !f.visible);
    console.log('Hidden filters:', hidden.map(f => f.label));
    return hidden;
  }

  addFilter(filterName: string): void {
    console.log('Adding filter:', filterName);
    const filter = this.availableFilters.find(f => f.name === filterName);
    if (filter) {
      console.log('Filter found, setting visible to true');
      filter.visible = true;
      filter.expanded = true;
    }
    this.showFilterDropdown = false;
  }

  toggleFilterDropdown(): void {
    this.showFilterDropdown = !this.showFilterDropdown;
  }

  toggleFilter(filter: FilterDef): void {
    filter.expanded = !filter.expanded;
  }

  canRemoveFilter(filter: FilterDef): boolean {
    return true; // All filters can be removed in legacy jBilling
  }

  isFilterActive(filter: FilterDef): boolean {
    if (filter.type === 'text') {
      return filter.value !== '';
    }
    return filter.value !== null && filter.value !== undefined && filter.value !== '';
  }

  loadConfigurations(): void {
    this.mediationService.getAllConfigurations().subscribe({
      next: (configs) => {
        this.configurations = configs || [];
        // Update configuration filter options
        const configFilter = this.availableFilters.find(f => f.name === 'configuration');
        if (configFilter) {
          configFilter.options = [
            { label: 'All', value: '' },
            ...configs.map(c => ({ label: c.name, value: c.id?.toString() || '' }))
          ];
        }
      },
      error: (err) => {
        console.error('Failed to load configurations:', err);
      }
    });
  }

  applyFilters(): void {
    this.currentPage = 1;
    
    // Build search criteria from filters
    const criteria: MediationProcessSearchCriteria = {};
    
    // Get configuration filter value
    const configFilter = this.availableFilters.find(f => f.name === 'configuration');
    if (configFilter && configFilter.value) {
      criteria.configurationId = parseInt(configFilter.value);
    }
    
    if (this.dateFrom) {
      criteria.startDateFrom = new Date(this.dateFrom).toISOString();
    }
    
    if (this.dateTo) {
      criteria.startDateTo = new Date(this.dateTo).toISOString();
    }
    
    if (this.minRecords !== null) {
      criteria.ordersAffectedMin = this.minRecords;
    }
    
    if (this.maxRecords !== null) {
      criteria.ordersAffectedMax = this.maxRecords;
    }
    
    // If any criteria is set, use search, otherwise use getAllProcesses
    if (Object.keys(criteria).length > 0) {
      this.loadProcessesWithCriteria(criteria);
    } else {
      this.loadProcesses();
    }
  }

  clearFilters(): void {
    this.selectedConfigId = '';
    this.selectedStatus = '';
    this.dateFrom = '';
    this.dateTo = '';
    this.minRecords = null;
    this.maxRecords = null;
    this.applyFilters();
  }

  removeFilter(filterName: string): void {
    console.log('Removing filter:', filterName);
    const filter = this.availableFilters.find(f => f.name === filterName);
    if (filter) {
      console.log('Filter found, setting visible to false');
      filter.visible = false;
      filter.value = filter.type === 'text' ? '' : null;
      this.applyFilters();
    }
  }

  loadProcessesWithCriteria(criteria: MediationProcessSearchCriteria): void {
    this.loading = true;
    this.error = null;
    
    const params = {
      page: this.currentPage - 1,
      size: this.pageSize,
      sort: this.sortField,
      order: this.sortOrder
    };
    
    this.mediationService.searchProcesses(criteria, params).subscribe({
      next: (response) => {
        this.processes = response.content;
        this.totalCount = response.totalElements;
        this.totalPages = response.totalPages;
        this.loading = false;
      },
      error: (err) => {
        this.error = `Failed to search mediation processes: ${err.message}`;
        this.loading = false;
      }
    });
  }

  loadProcesses(): void {
    this.loading = true;
    this.error = null;
    
    const params = {
      page: this.currentPage - 1,
      size: this.pageSize,
      sort: `${this.sortField},${this.sortOrder}`
    };
    
    this.mediationService.getAllProcesses(params).subscribe({
      next: (response) => {
        if (response && (response as any).content) {
          const pagedResponse = response as any;
          this.processes = pagedResponse.content;
          this.totalCount = pagedResponse.totalElements;
          this.totalPages = pagedResponse.totalPages;
        } else {
          this.processes = response as MediationProcess[] || [];
          this.totalCount = this.processes.length;
          this.totalPages = 1;
        }
        this.loading = false;
      },
      error: (err) => {
        this.error = `Failed to load mediation processes: ${err.message}`;
        this.loading = false;
      }
    });
  }

  selectProcess(process: MediationProcess): void {
    this.selectedProcess = process;
    this.loadProcessDetails(process.id!);
  }

  loadProcessDetails(processId: number): void {
    this.mediationService.getProcessDetails(processId).subscribe({
      next: (details) => {
        if (this.selectedProcess && this.selectedProcess.id === processId) {
          this.selectedProcess = { ...this.selectedProcess, ...details };
        }
      },
      error: (err) => {
        console.error('Failed to load process details:', err);
      }
    });
  }

  isProcessSelected(process: MediationProcess): boolean {
    return this.selectedProcess?.id === process.id;
  }

  trackByProcessId(index: number, process: MediationProcess): number {
    return process.id!;
  }

  sortBy(field: string): void {
    if (this.sortField === field) {
      this.sortOrder = this.sortOrder === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortOrder = 'asc';
    }
    this.currentPage = 1;
    this.loadProcesses();
  }

  previousPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
      this.loadProcesses();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
      this.loadProcesses();
    }
  }

  getRuntime(startDate: string, endDate: string): string {
    if (!startDate || !endDate) return '-';
    
    const start = new Date(startDate);
    const end = new Date(endDate);
    const diffMs = end.getTime() - start.getTime();
    
    const hours = Math.floor(diffMs / (1000 * 60 * 60));
    const minutes = Math.floor((diffMs % (1000 * 60 * 60)) / (1000 * 60));
    const seconds = Math.floor((diffMs % (1000 * 60)) / 1000);
    
    return `${hours}h ${minutes}m ${seconds}s`;
  }

  viewProcess(id: number): void {
    this.router.navigate(['/mediation', id]);
  }

  viewRecords(processId: number): void {
    this.router.navigate(['/mediation', processId, 'records']);
  }

  downloadReport(processId: number): void {
    this.mediationService.downloadProcessReport(processId).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `mediation-process-${processId}-report.csv`;
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        console.error('Failed to download report:', err);
      }
    });
  }

  uploadCDR(): void {
    this.router.navigate(['/mediation/upload']);
  }

  manageConfigurations(): void {
    this.router.navigate(['/mediation/config']);
  }

  runMediation(): void {
    if (!this.runConfigId) {
      alert('Please select a configuration');
      return;
    }

    const configId = parseInt(this.runConfigId);
    console.log('Running mediation for config:', configId, {
      validateOnly: this.validateOnly,
      skipDuplicates: this.skipDuplicates,
      generateReport: this.generateReport
    });
    
    alert('Mediation process started for configuration ' + configId);
    this.loadProcesses();
  }

  loadSampleData(): void {
    this.loading = true;
    this.dataLoader.loadSampleData().subscribe({
      next: () => {
        alert('Sample configurations loaded successfully');
        this.loadConfigurations();
        this.loadProcesses();
        this.loading = false;
      },
      error: (err) => {
        alert('Failed to load sample data: ' + err.message);
        this.loading = false;
      }
    });
  }
}