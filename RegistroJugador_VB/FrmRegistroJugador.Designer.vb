<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmRegistroJugador
    Inherits System.Windows.Forms.Form

    'Form replaces dispose to clean up the component list.
    <System.Diagnostics.DebuggerNonUserCode()> _
    Protected Overrides Sub Dispose(ByVal disposing As Boolean)
        Try
            If disposing AndAlso components IsNot Nothing Then
                components.Dispose()
            End If
        Finally
            MyBase.Dispose(disposing)
        End Try
    End Sub

    'Required by the Windows Form Designer
    Private components As System.ComponentModel.IContainer

    'NOTE: The Windows Form Designer requires the following procedure
    'It can be modified using the Windows Form Designer.
    'Do not modify it using the code editor.
    <System.Diagnostics.DebuggerStepThrough()> _
    Private Sub InitializeComponent()
        Me.TableLayoutPanel1 = New System.Windows.Forms.TableLayoutPanel()
        Me.lblNombre = New System.Windows.Forms.Label()
        Me.txtNombre = New System.Windows.Forms.TextBox()
        Me.lblApellido = New System.Windows.Forms.Label()
        Me.txtApellido = New System.Windows.Forms.TextBox()
        Me.lblSexo = New System.Windows.Forms.Label()
        Me.cboSexo = New System.Windows.Forms.ComboBox()
        Me.lblEdad = New System.Windows.Forms.Label()
        Me.numEdad = New System.Windows.Forms.NumericUpDown()
        Me.lblCorreo = New System.Windows.Forms.Label()
        Me.txtCorreo = New System.Windows.Forms.TextBox()
        Me.lblClave = New System.Windows.Forms.Label()
        Me.txtClave = New System.Windows.Forms.TextBox()
        Me.lblConfirmar = New System.Windows.Forms.Label()
        Me.txtConfirmar = New System.Windows.Forms.TextBox()
        Me.FlowLayoutPanel1 = New System.Windows.Forms.FlowLayoutPanel()
        Me.btnCancelar = New System.Windows.Forms.Button()
        Me.btnRegistrar = New System.Windows.Forms.Button()
        Me.TableLayoutPanel1.SuspendLayout()
        CType(Me.numEdad, System.ComponentModel.ISupportInitialize).BeginInit()
        Me.FlowLayoutPanel1.SuspendLayout()
        Me.SuspendLayout()
        '
        'TableLayoutPanel1
        '
        Me.TableLayoutPanel1.AutoSize = True
        Me.TableLayoutPanel1.AutoSizeMode = System.Windows.Forms.AutoSizeMode.GrowAndShrink
        Me.TableLayoutPanel1.CellBorderStyle = System.Windows.Forms.TableLayoutPanelCellBorderStyle.None
        Me.TableLayoutPanel1.ColumnCount = 2
        Me.TableLayoutPanel1.ColumnStyles.Add(New System.Windows.Forms.ColumnStyle(System.Windows.Forms.SizeType.Percent, 35.0!))
        Me.TableLayoutPanel1.ColumnStyles.Add(New System.Windows.Forms.ColumnStyle(System.Windows.Forms.SizeType.Percent, 65.0!))
        Me.TableLayoutPanel1.Controls.Add(Me.lblNombre, 0, 0)
        Me.TableLayoutPanel1.Controls.Add(Me.txtNombre, 1, 0)
        Me.TableLayoutPanel1.Controls.Add(Me.lblApellido, 0, 1)
        Me.TableLayoutPanel1.Controls.Add(Me.txtApellido, 1, 1)
        Me.TableLayoutPanel1.Controls.Add(Me.lblSexo, 0, 2)
        Me.TableLayoutPanel1.Controls.Add(Me.cboSexo, 1, 2)
        Me.TableLayoutPanel1.Controls.Add(Me.lblEdad, 0, 3)
        Me.TableLayoutPanel1.Controls.Add(Me.numEdad, 1, 3)
        Me.TableLayoutPanel1.Controls.Add(Me.lblCorreo, 0, 4)
        Me.TableLayoutPanel1.Controls.Add(Me.txtCorreo, 1, 4)
        Me.TableLayoutPanel1.Controls.Add(Me.lblClave, 0, 5)
        Me.TableLayoutPanel1.Controls.Add(Me.txtClave, 1, 5)
        Me.TableLayoutPanel1.Controls.Add(Me.lblConfirmar, 0, 6)
        Me.TableLayoutPanel1.Controls.Add(Me.txtConfirmar, 1, 6)
        Me.TableLayoutPanel1.Controls.Add(Me.FlowLayoutPanel1, 0, 7)
        Me.TableLayoutPanel1.Dock = System.Windows.Forms.DockStyle.Fill
        Me.TableLayoutPanel1.Location = New System.Drawing.Point(0, 0)
        Me.TableLayoutPanel1.Margin = New System.Windows.Forms.Padding(0)
        Me.TableLayoutPanel1.Name = "TableLayoutPanel1"
        Me.TableLayoutPanel1.Padding = New System.Windows.Forms.Padding(10)
        Me.TableLayoutPanel1.RowCount = 8
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle())
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle())
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle())
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle())
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle())
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle())
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle())
        Me.TableLayoutPanel1.RowStyles.Add(New System.Windows.Forms.RowStyle(System.Windows.Forms.SizeType.Absolute, 60.0!))
        Me.TableLayoutPanel1.Size = New System.Drawing.Size(500, 400)
        Me.TableLayoutPanel1.TabIndex = 0
        '
        'lblNombre
        '
        Me.lblNombre.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.lblNombre.AutoSize = True
        Me.lblNombre.Location = New System.Drawing.Point(3, 9)
        Me.lblNombre.Name = "lblNombre"
        Me.lblNombre.Size = New System.Drawing.Size(58, 19)
        Me.lblNombre.TabIndex = 0
        Me.lblNombre.Text = "Nombre"
        '
        'txtNombre
        '
        Me.txtNombre.Anchor = CType((System.Windows.Forms.AnchorStyles.Left Or System.Windows.Forms.AnchorStyles.Right), System.Windows.Forms.AnchorStyles)
        Me.txtNombre.Location = New System.Drawing.Point(171, 5)
        Me.txtNombre.Margin = New System.Windows.Forms.Padding(3, 5, 3, 5)
        Me.txtNombre.MaxLength = 100
        Me.txtNombre.Name = "txtNombre"
        Me.txtNombre.Size = New System.Drawing.Size(306, 25)
        Me.txtNombre.TabIndex = 1
        '
        'lblApellido
        '
        Me.lblApellido.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.lblApellido.AutoSize = True
        Me.lblApellido.Location = New System.Drawing.Point(3, 44)
        Me.lblApellido.Name = "lblApellido"
        Me.lblApellido.Size = New System.Drawing.Size(61, 19)
        Me.lblApellido.TabIndex = 2
        Me.lblApellido.Text = "Apellido"
        '
        'txtApellido
        '
        Me.txtApellido.Anchor = CType((System.Windows.Forms.AnchorStyles.Left Or System.Windows.Forms.AnchorStyles.Right), System.Windows.Forms.AnchorStyles)
        Me.txtApellido.Location = New System.Drawing.Point(171, 40)
        Me.txtApellido.Margin = New System.Windows.Forms.Padding(3, 5, 3, 5)
        Me.txtApellido.MaxLength = 100
        Me.txtApellido.Name = "txtApellido"
        Me.txtApellido.Size = New System.Drawing.Size(306, 25)
        Me.txtApellido.TabIndex = 3
        '
        'lblSexo
        '
        Me.lblSexo.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.lblSexo.AutoSize = True
        Me.lblSexo.Location = New System.Drawing.Point(3, 79)
        Me.lblSexo.Name = "lblSexo"
        Me.lblSexo.Size = New System.Drawing.Size(39, 19)
        Me.lblSexo.TabIndex = 4
        Me.lblSexo.Text = "Sexo"
        '
        'cboSexo
        '
        Me.cboSexo.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.cboSexo.DropDownStyle = System.Windows.Forms.ComboBoxStyle.DropDownList
        Me.cboSexo.FormattingEnabled = True
        Me.cboSexo.Location = New System.Drawing.Point(171, 75)
        Me.cboSexo.Margin = New System.Windows.Forms.Padding(3, 5, 3, 5)
        Me.cboSexo.Name = "cboSexo"
        Me.cboSexo.Size = New System.Drawing.Size(180, 25)
        Me.cboSexo.TabIndex = 5
        '
        'lblEdad
        '
        Me.lblEdad.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.lblEdad.AutoSize = True
        Me.lblEdad.Location = New System.Drawing.Point(3, 114)
        Me.lblEdad.Name = "lblEdad"
        Me.lblEdad.Size = New System.Drawing.Size(38, 19)
        Me.lblEdad.TabIndex = 6
        Me.lblEdad.Text = "Edad"
        '
        'numEdad
        '
        Me.numEdad.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.numEdad.Location = New System.Drawing.Point(171, 110)
        Me.numEdad.Margin = New System.Windows.Forms.Padding(3, 5, 3, 5)
        Me.numEdad.Minimum = New Decimal(New Integer() {0, 0, 0, 0})
        Me.numEdad.Maximum = New Decimal(New Integer() {120, 0, 0, 0})
        Me.numEdad.Name = "numEdad"
        Me.numEdad.Size = New System.Drawing.Size(80, 25)
        Me.numEdad.TabIndex = 7
        '
        'lblCorreo
        '
        Me.lblCorreo.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.lblCorreo.AutoSize = True
        Me.lblCorreo.Location = New System.Drawing.Point(3, 149)
        Me.lblCorreo.Name = "lblCorreo"
        Me.lblCorreo.Size = New System.Drawing.Size(50, 19)
        Me.lblCorreo.TabIndex = 8
        Me.lblCorreo.Text = "Correo"
        '
        'txtCorreo
        '
        Me.txtCorreo.Anchor = CType((System.Windows.Forms.AnchorStyles.Left Or System.Windows.Forms.AnchorStyles.Right), System.Windows.Forms.AnchorStyles)
        Me.txtCorreo.Location = New System.Drawing.Point(171, 145)
        Me.txtCorreo.Margin = New System.Windows.Forms.Padding(3, 5, 3, 5)
        Me.txtCorreo.MaxLength = 150
        Me.txtCorreo.Name = "txtCorreo"
        Me.txtCorreo.Size = New System.Drawing.Size(306, 25)
        Me.txtCorreo.TabIndex = 9
        '
        'lblClave
        '
        Me.lblClave.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.lblClave.AutoSize = True
        Me.lblClave.Location = New System.Drawing.Point(3, 184)
        Me.lblClave.Name = "lblClave"
        Me.lblClave.Size = New System.Drawing.Size(42, 19)
        Me.lblClave.TabIndex = 10
        Me.lblClave.Text = "Clave"
        '
        'txtClave
        '
        Me.txtClave.Anchor = CType((System.Windows.Forms.AnchorStyles.Left Or System.Windows.Forms.AnchorStyles.Right), System.Windows.Forms.AnchorStyles)
        Me.txtClave.Location = New System.Drawing.Point(171, 180)
        Me.txtClave.Margin = New System.Windows.Forms.Padding(3, 5, 3, 5)
        Me.txtClave.MaxLength = 100
        Me.txtClave.Name = "txtClave"
        Me.txtClave.Size = New System.Drawing.Size(306, 25)
        Me.txtClave.TabIndex = 11
        Me.txtClave.UseSystemPasswordChar = True
        '
        'lblConfirmar
        '
        Me.lblConfirmar.Anchor = System.Windows.Forms.AnchorStyles.Left
        Me.lblConfirmar.AutoSize = True
        Me.lblConfirmar.Location = New System.Drawing.Point(3, 219)
        Me.lblConfirmar.Name = "lblConfirmar"
        Me.lblConfirmar.Size = New System.Drawing.Size(116, 19)
        Me.lblConfirmar.TabIndex = 12
        Me.lblConfirmar.Text = "Confirmar Clave"
        '
        'txtConfirmar
        '
        Me.txtConfirmar.Anchor = CType((System.Windows.Forms.AnchorStyles.Left Or System.Windows.Forms.AnchorStyles.Right), System.Windows.Forms.AnchorStyles)
        Me.txtConfirmar.Location = New System.Drawing.Point(171, 215)
        Me.txtConfirmar.Margin = New System.Windows.Forms.Padding(3, 5, 3, 5)
        Me.txtConfirmar.MaxLength = 100
        Me.txtConfirmar.Name = "txtConfirmar"
        Me.txtConfirmar.Size = New System.Drawing.Size(306, 25)
        Me.txtConfirmar.TabIndex = 13
        Me.txtConfirmar.UseSystemPasswordChar = True
        '
        'FlowLayoutPanel1
        '
        Me.TableLayoutPanel1.SetColumnSpan(Me.FlowLayoutPanel1, 2)
        Me.FlowLayoutPanel1.AutoSize = True
        Me.FlowLayoutPanel1.AutoSizeMode = System.Windows.Forms.AutoSizeMode.GrowAndShrink
        Me.FlowLayoutPanel1.Controls.Add(Me.btnCancelar)
        Me.FlowLayoutPanel1.Controls.Add(Me.btnRegistrar)
        Me.FlowLayoutPanel1.Dock = System.Windows.Forms.DockStyle.Fill
        Me.FlowLayoutPanel1.FlowDirection = System.Windows.Forms.FlowDirection.RightToLeft
        Me.FlowLayoutPanel1.Location = New System.Drawing.Point(10, 272)
        Me.FlowLayoutPanel1.Margin = New System.Windows.Forms.Padding(0, 20, 0, 0)
        Me.FlowLayoutPanel1.Name = "FlowLayoutPanel1"
        Me.FlowLayoutPanel1.Size = New System.Drawing.Size(480, 60)
        Me.FlowLayoutPanel1.TabIndex = 14
        Me.FlowLayoutPanel1.WrapContents = False
        '
        'btnCancelar
        '
        Me.btnCancelar.DialogResult = System.Windows.Forms.DialogResult.Cancel
        Me.btnCancelar.Margin = New System.Windows.Forms.Padding(5)
        Me.btnCancelar.Name = "btnCancelar"
        Me.btnCancelar.Size = New System.Drawing.Size(100, 30)
        Me.btnCancelar.TabIndex = 0
        Me.btnCancelar.Text = "Cancelar"
        Me.btnCancelar.UseVisualStyleBackColor = True
        '
        'btnRegistrar
        '
        Me.btnRegistrar.Margin = New System.Windows.Forms.Padding(5)
        Me.btnRegistrar.Name = "btnRegistrar"
        Me.btnRegistrar.Size = New System.Drawing.Size(100, 30)
        Me.btnRegistrar.TabIndex = 1
        Me.btnRegistrar.Text = "Registrar"
        Me.btnRegistrar.UseVisualStyleBackColor = True
        '
        'FrmRegistroJugador
        '
        Me.AcceptButton = Me.btnRegistrar
        Me.AutoScaleDimensions = New System.Drawing.SizeF(8.0!, 23.0!)
        Me.AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font
        Me.CancelButton = Me.btnCancelar
        Me.ClientSize = New System.Drawing.Size(500, 400)
        Me.Controls.Add(Me.TableLayoutPanel1)
        Me.Font = New System.Drawing.Font("Segoe UI", 10.0!, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, CType(0, Byte))
        Me.FormBorderStyle = System.Windows.Forms.FormBorderStyle.FixedDialog
        Me.Margin = New System.Windows.Forms.Padding(3, 4, 3, 4)
        Me.MaximizeBox = False
        Me.Name = "FrmRegistroJugador"
        Me.StartPosition = System.Windows.Forms.FormStartPosition.CenterScreen
        Me.Text = "Registro de Jugador"
        Me.TableLayoutPanel1.ResumeLayout(False)
        Me.TableLayoutPanel1.PerformLayout()
        CType(Me.numEdad, System.ComponentModel.ISupportInitialize).EndInit()
        Me.FlowLayoutPanel1.ResumeLayout(False)
        Me.ResumeLayout(False)

    End Sub

    Friend WithEvents TableLayoutPanel1 As System.Windows.Forms.TableLayoutPanel
    Friend WithEvents lblNombre As System.Windows.Forms.Label
    Friend WithEvents txtNombre As System.Windows.Forms.TextBox
    Friend WithEvents lblApellido As System.Windows.Forms.Label
    Friend WithEvents txtApellido As System.Windows.Forms.TextBox
    Friend WithEvents lblSexo As System.Windows.Forms.Label
    Friend WithEvents cboSexo As System.Windows.Forms.ComboBox
    Friend WithEvents lblEdad As System.Windows.Forms.Label
    Friend WithEvents numEdad As System.Windows.Forms.NumericUpDown
    Friend WithEvents lblCorreo As System.Windows.Forms.Label
    Friend WithEvents txtCorreo As System.Windows.Forms.TextBox
    Friend WithEvents lblClave As System.Windows.Forms.Label
    Friend WithEvents txtClave As System.Windows.Forms.TextBox
    Friend WithEvents lblConfirmar As System.Windows.Forms.Label
    Friend WithEvents txtConfirmar As System.Windows.Forms.TextBox
    Friend WithEvents FlowLayoutPanel1 As System.Windows.Forms.FlowLayoutPanel
    Friend WithEvents btnCancelar As System.Windows.Forms.Button
    Friend WithEvents btnRegistrar As System.Windows.Forms.Button
End Class
