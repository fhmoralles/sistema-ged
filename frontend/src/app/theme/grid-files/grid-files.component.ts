import { Component, Input, OnInit } from '@angular/core';
import { StorageService } from 'src/app/shared/services/storage.service';
import { SysFileDTO } from 'src/app/shared/services/sys-file.service';


@Component({
  selector: 'app-grid-files',
  templateUrl: './grid-files.component.html',
  providers: []
})
export class GridFilesComponent implements OnInit {

  @Input() files: SysFileDTO;

  loading = false;

  constructor(
    private storageService: StorageService
  ) {
  }

  ngOnInit(): void {
  }

  downLoadFile(file: SysFileDTO) {
    this.loading = true;
    this.storageService.getImage(file.objectKey)
      .pipe()
      .subscribe(
        (response) => {
          console.log(response);
          const blob = new Blob([response], { type: 'application/' + file.type });
          const url = window.URL.createObjectURL(blob);

          Object.assign(document.createElement('a'), {
            target: '_blank',
            download: file.name + '.' + file.type,
            href: url,
          }).click();

          this.loading = false;
        });
  }

  isImage(url: any) {
    return url.indexOf('.jpg') >= 0 || url.indexOf('.PNG') >= 0 || url.indexOf('.jpeg') >= 0;
  }

  isVideo(url: any) {
    return url.indexOf('.mp4') >= 0;
  }

  isPdf(url: any) {
    return url.indexOf('.pdf') >= 0;
  }

  isDoc(url: any) {
    return url.indexOf('.docx') >= 0 || url.indexOf('.doc') >= 0 || url.indexOf('.odt') >= 0;
  }

  isExcel(url: any) {
    return url.indexOf('.xlsx') >= 0 || url.indexOf('.xls') >= 0;
  }

  isFile(url: any) {
    return !this.isImage(url) && !this.isPdf(url) && !this.isDoc(url) && !this.isExcel(url) && !this.isVideo(url);
  }


}
