import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { UntypedFormBuilder, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { AuthService } from 'src/app/auth/auth.service';
import { AbstractFormComponent } from '../shared/utils/abstract-form-component';
import { passwordConfirmationValidation } from '../shared/utils/form-validators';
import { untilComponentDestroyed } from '@w11k/ngx-componentdestroyed';
import { ServiceError } from '../shared/services/api.service';
import { DirectLinkDTO, DirectLinkService } from './direct-link.service';
import { DocumentFullDTO, DocumentService } from '../document/document.service';
import { StorageService } from '../shared/services/storage.service';

@Component({
  selector: 'app-direct-link-page',
  templateUrl: './direct-link-page.component.html',
  styleUrls: ['./direct-link-page.component.scss']
})
export class DirectLinkPageComponent extends AbstractFormComponent implements OnInit {

  token: string;
  isVisible: boolean = false;
  passwordVisible = false;
  documentSelect: DocumentFullDTO | null = null;
  directLinkDTO: DirectLinkDTO | null = null;

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private fb: UntypedFormBuilder,
    private directLinkService: DirectLinkService,
    private documentService: DocumentService,
    private storageService: StorageService,
    message: NzMessageService,
  ) {
    super(message);
  }

  ngOnInit(): void {
    //ARQUIVO / DOCUMENTO.
    this.loading = false;
    const { token } = this.route.snapshot.queryParams;
    this.token = token;

    if (token == null) {
      this.router.navigate(['/login']);
    }

    console.log(token);
    this.token = token;
    this.isVisible = true;

    this.form = this.fb.group({
      login: [null, [Validators.required, Validators.email]],
      password: [null, [Validators.required]],
      library: [null, []],
      document: [null, []],
    });

    //this.form = this.fb.group({
    //  newPassword: [null, [Validators.required]],
    //  passwordConfirmation: [null, [Validators.required, passwordConfirmationValidation('newPassword')]],
    //});
  }

  get successMessage() {
    return 'Senha alterada com sucesso!';
  }

  doSubmit() {
    return this.authService.updatePassword(this.token, this.form.value.newPassword);
  }

  goBack() {
    this.router.navigate(['/']);
  }

  afterSubmitSuccess() {
    this.router.navigate(['/login']);
  }

  handleCancel() {
    this.router.navigate(['/login']);
  }

  handleOk() {

    this.loading = true;
    this.authService.login(this.form.value)
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        () => {
          //localStorage.setItem('language', JSON.stringify(this.translations));
          //this.router.navigate(['/dashboard']);
          //this.loading = false;
          this.validateToken();
        },
        (error: ServiceError) => {
          this.message.error(error.message);
          this.loading = false;
        }
      );
  }

  validateToken() {
    this.directLinkService.validateToken({ token: this.token })
      .pipe(untilComponentDestroyed(this))
      .subscribe(
        (response) => {
          console.log(response);
          this.router.navigate(['/document-link', 'DOCUMENT', response.id]);
          //this.router.navigate(['client', client.id]);
          /*
          this.directLinkDTO = response;
          if (this.directLinkDTO.type == 'DOCUMENT') {
            this.getDocument();
          } else {
            this.getFile();
          }
          */
        },
        (error: ServiceError) => {
          this.message.error(error.message);
          this.loading = false;
        }
      );
  }

  /*
  getDocument(){
    this.documentService.get(Number( this.directLinkDTO?.id) || -1)
    .pipe(untilComponentDestroyed(this))
    .subscribe(
      (document) => {
        this.loading = false;
        this.isVisible = false;
        this.documentSelect = document;
      },
      (error: ServiceError) => {
        this.loading = false;
        this.message.error(error.message);
      }
    );
  }

  getFile() {

    this.directLinkService.getDocumentFile(Number(this.directLinkDTO?.id))
      .pipe()
      .subscribe(
        (documentFile) => {
          this.storageService.getFile(this.directLinkDTO?.id || '')
          .pipe()
          .subscribe(
            (response) => {
              const blob = new Blob([response], { type: 'application/' + documentFile.file.type });
              const url = window.URL.createObjectURL(blob);
    
              Object.assign(document.createElement('a'), {
                target: '_blank',
                download: documentFile.file.name + '.' + documentFile.file.type,
                href: url,
              }).click();
              this.loading = false;
            },
            (e) => {
              this.loading = false;
            });
        },
        (e) => {
          this.loading = false;
        });
  }
  */
}
