/**
 * JavaScript customizado para o Sistema de Gestão de Catequese
 */

// Namespace da aplicação
var CatequeseApp = {
    
    // Configurações globais
    config: {
        loadingDelay: 300,
        toastDuration: 5000
    },
    
    // Inicialização da aplicação
    init: function() {
        console.log('Inicializando Sistema de Gestão de Catequese...');
        
        // Configurar interceptadores AJAX
        this.setupAjaxInterceptors();
        
        // Configurar menu responsivo
        this.setupResponsiveMenu();
        
        // Configurar tooltips
        this.setupTooltips();
        
        // Configurar máscaras de input
        this.setupInputMasks();
        
        console.log('Sistema inicializado com sucesso!');
    },
    
    // Configurar interceptadores AJAX para loading
    setupAjaxInterceptors: function() {
        var self = this;
        
        // Mostrar loading no início das requisições AJAX
        $(document).ajaxStart(function() {
            setTimeout(function() {
                self.showLoading();
            }, self.config.loadingDelay);
        });
        
        // Esconder loading no fim das requisições AJAX
        $(document).ajaxStop(function() {
            self.hideLoading();
        });
        
        // Tratar erros AJAX
        $(document).ajaxError(function(event, xhr, settings, error) {
            self.hideLoading();
            console.error('Erro AJAX:', error);
            
            if (xhr.status === 401) {
                self.showMessage('error', 'Sessão Expirada', 'Por favor, faça login novamente.');
                setTimeout(function() {
                    window.location.href = '/pages/auth/login.xhtml';
                }, 2000);
            } else if (xhr.status === 403) {
                self.showMessage('error', 'Acesso Negado', 'Você não tem permissão para esta operação.');
            } else if (xhr.status >= 500) {
                self.showMessage('error', 'Erro do Servidor', 'Ocorreu um erro interno. Tente novamente.');
            }
        });
    },
    
    // Configurar menu responsivo
    setupResponsiveMenu: function() {
        // Toggle do menu em dispositivos móveis
        $('.menu-toggle').on('click', function() {
            $('.layout-sidebar').toggleClass('active');
        });
        
        // Fechar menu ao clicar fora
        $(document).on('click', function(e) {
            if (!$(e.target).closest('.layout-sidebar, .menu-toggle').length) {
                $('.layout-sidebar').removeClass('active');
            }
        });
        
        // Submenu toggle
        $('.layout-submenu-toggler').on('click', function(e) {
            e.preventDefault();
            var $submenu = $(this).closest('.layout-menuitem').find('.layout-submenu');
            $submenu.slideToggle(200);
            $(this).toggleClass('rotated');
        });
    },
    
    // Configurar tooltips
    setupTooltips: function() {
        // Inicializar tooltips do PrimeFaces
        if (typeof PF !== 'undefined') {
            $('[title]').each(function() {
                $(this).attr('data-toggle', 'tooltip');
            });
        }
    },
    
    // Configurar máscaras de input
    setupInputMasks: function() {
        // Máscara para CPF
        $('.cpf-mask').mask('000.000.000-00', {
            placeholder: '___.___.___-__'
        });
        
        // Máscara para telefone
        $('.phone-mask').mask('(00) 00000-0000', {
            placeholder: '(__) _____-____'
        });
        
        // Máscara para CEP
        $('.cep-mask').mask('00000-000', {
            placeholder: '_____-___'
        });
    },
    
    // Mostrar overlay de loading
    showLoading: function() {
        $('#loading-overlay').fadeIn(200);
    },
    
    // Esconder overlay de loading
    hideLoading: function() {
        $('#loading-overlay').fadeOut(200);
    },
    
    // Mostrar mensagem toast
    showMessage: function(type, title, message) {
        var severity = type === 'error' ? 'error' : 
                      type === 'warning' ? 'warn' : 
                      type === 'success' ? 'info' : 'info';
        
        if (typeof PF !== 'undefined' && PF('growl')) {
            PF('growl').renderMessage({
                summary: title,
                detail: message,
                severity: severity
            });
        } else {
            // Fallback para console
            console.log(type.toUpperCase() + ': ' + title + ' - ' + message);
        }
    },
    
    // Confirmar ação
    confirmAction: function(message, callback) {
        if (typeof PF !== 'undefined' && PF('confirmDialog')) {
            PF('confirmDialog').show();
            window.confirmCallback = callback;
        } else {
            if (confirm(message)) {
                callback();
            }
        }
    },
    
    // Validar formulário
    validateForm: function(formId) {
        var isValid = true;
        var $form = $('#' + formId);
        
        // Validar campos obrigatórios
        $form.find('[required]').each(function() {
            var $field = $(this);
            if (!$field.val() || $field.val().trim() === '') {
                $field.addClass('ui-state-error');
                isValid = false;
            } else {
                $field.removeClass('ui-state-error');
            }
        });
        
        // Validar CPF
        $form.find('.cpf-field').each(function() {
            var $field = $(this);
            var cpf = $field.val().replace(/\D/g, '');
            if (cpf && !CatequeseApp.utils.isValidCPF(cpf)) {
                $field.addClass('ui-state-error');
                isValid = false;
            } else {
                $field.removeClass('ui-state-error');
            }
        });
        
        // Validar email
        $form.find('.email-field').each(function() {
            var $field = $(this);
            var email = $field.val();
            if (email && !CatequeseApp.utils.isValidEmail(email)) {
                $field.addClass('ui-state-error');
                isValid = false;
            } else {
                $field.removeClass('ui-state-error');
            }
        });
        
        return isValid;
    },
    
    // Utilitários
    utils: {
        
        // Validar CPF
        isValidCPF: function(cpf) {
            cpf = cpf.replace(/\D/g, '');
            
            if (cpf.length !== 11 || /^(\d)\1{10}$/.test(cpf)) {
                return false;
            }
            
            var sum = 0;
            for (var i = 0; i < 9; i++) {
                sum += parseInt(cpf.charAt(i)) * (10 - i);
            }
            var remainder = 11 - (sum % 11);
            var digit1 = remainder < 10 ? remainder : 0;
            
            if (parseInt(cpf.charAt(9)) !== digit1) {
                return false;
            }
            
            sum = 0;
            for (var i = 0; i < 10; i++) {
                sum += parseInt(cpf.charAt(i)) * (11 - i);
            }
            remainder = 11 - (sum % 11);
            var digit2 = remainder < 10 ? remainder : 0;
            
            return parseInt(cpf.charAt(10)) === digit2;
        },
        
        // Validar email
        isValidEmail: function(email) {
            var regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            return regex.test(email);
        },
        
        // Formatar CPF
        formatCPF: function(cpf) {
            cpf = cpf.replace(/\D/g, '');
            return cpf.replace(/(\d{3})(\d{3})(\d{3})(\d{2})/, '$1.$2.$3-$4');
        },
        
        // Formatar telefone
        formatPhone: function(phone) {
            phone = phone.replace(/\D/g, '');
            if (phone.length === 11) {
                return phone.replace(/(\d{2})(\d{5})(\d{4})/, '($1) $2-$3');
            } else if (phone.length === 10) {
                return phone.replace(/(\d{2})(\d{4})(\d{4})/, '($1) $2-$3');
            }
            return phone;
        },
        
        // Calcular idade
        calculateAge: function(birthDate) {
            var today = new Date();
            var birth = new Date(birthDate);
            var age = today.getFullYear() - birth.getFullYear();
            var monthDiff = today.getMonth() - birth.getMonth();
            
            if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
                age--;
            }
            
            return age;
        },
        
        // Debounce function
        debounce: function(func, wait) {
            var timeout;
            return function executedFunction() {
                var context = this;
                var args = arguments;
                var later = function() {
                    timeout = null;
                    func.apply(context, args);
                };
                clearTimeout(timeout);
                timeout = setTimeout(later, wait);
            };
        }
    }
};

// Inicializar quando o documento estiver pronto
$(document).ready(function() {
    CatequeseApp.init();
});

// Callback global para confirmação
function confirmCallback() {
    if (window.confirmCallback) {
        window.confirmCallback();
        window.confirmCallback = null;
    }
}