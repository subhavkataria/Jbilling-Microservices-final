import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MediationService, MediationConfiguration } from '../services/mediation.service';

@Component({
  selector: 'app-mediation-upload',
  templateUrl: './mediation-upload.component.html',
  styleUrls: ['./mediation-upload.component.css']
})
export class MediationUploadComponent implements OnInit {
  configId: number | null = null;
  configurations: MediationConfiguration[] = [];
  selectedFile: File | null = null;
  loading = false;
  error: string | null = null;
  success: string | null = null;
  
  validateOnly = false;
  skipDuplicates = true;
  generateReport = true;
  
  uploadProgress = 0;
  uploadStatus = '';

  constructor(
    private mediationService: MediationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadConfigurations();
  }

  loadConfigurations(): void {
    this.mediationService.getAllConfigurations().subscribe({
      next: (configs) => {
        this.configurations = configs || [];
        if (this.configurations.length === 1) {
          this.configId = this.configurations[0].id!;
        }
      },
      error: (err) => {
        this.error = `Failed to load configurations: ${err.message}`;
      }
    });
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      const allowedTypes = ['text/csv', 'text/plain', 'application/csv'];
      const fileType = file.type || 'text/csv';
      
      if (!allowedTypes.includes(fileType) && !file.name.toLowerCase().endsWith('.csv')) {
        this.error = 'Please select a valid CSV file';
        return;
      }
      
      const maxSize = 100 * 1024 * 1024;
      if (file.size > maxSize) {
        this.error = 'File size exceeds 100MB limit';
        return;
      }
      
      this.selectedFile = file;
      this.error = null;
    }
  }

  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }

  upload(): void {
    if (!this.selectedFile || !this.configId) {
      this.error = 'Please select a file and configuration';
      return;
    }

    this.loading = true;
    this.error = null;
    this.success = null;
    this.uploadProgress = 0;
    this.uploadStatus = 'Preparing upload...';

    const uploadOptions = {
      validateOnly: this.validateOnly,
      skipDuplicates: this.skipDuplicates,
      generateReport: this.generateReport
    };

    const progressInterval = setInterval(() => {
      if (this.uploadProgress < 90) {
        this.uploadProgress += Math.random() * 10;
        this.updateUploadStatus();
      }
    }, 500);

    this.mediationService.uploadCDRFile(this.configId, this.selectedFile, uploadOptions).subscribe({
      next: (response) => {
        clearInterval(progressInterval);
        this.uploadProgress = 100;
        this.uploadStatus = 'Upload completed successfully';
        
        if (this.validateOnly) {
          this.success = `File validation completed. ${response.validRecords || 0} valid records, ${response.invalidRecords || 0} invalid records.`;
        } else {
          this.success = `CDR file uploaded and processed successfully. Process ID: ${response.processId || 'N/A'}`;
        }
        
        this.loading = false;
        
        setTimeout(() => {
          if (response.processId) {
            this.router.navigate(['/mediation'], { queryParams: { processId: response.processId } });
          } else {
            this.router.navigate(['/mediation']);
          }
        }, 2000);
      },
      error: (err) => {
        clearInterval(progressInterval);
        this.error = `Upload failed: ${err.message}`;
        this.loading = false;
        this.uploadProgress = 0;
        this.uploadStatus = '';
      }
    });
  }

  private updateUploadStatus(): void {
    if (this.uploadProgress < 30) {
      this.uploadStatus = 'Uploading file...';
    } else if (this.uploadProgress < 60) {
      this.uploadStatus = 'Validating records...';
    } else if (this.uploadProgress < 90) {
      this.uploadStatus = 'Processing CDR data...';
    } else {
      this.uploadStatus = 'Finalizing...';
    }
  }

  cancel(): void {
    this.router.navigate(['/mediation']);
  }
}