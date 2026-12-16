<?xml version="1.0" encoding="UTF-8"?>
<?PowerDesigner AppLocale="UTF16" ID="{F0E7745F-6758-4B6F-8680-DD65FD512ED8}" Label="" LastModificationDate="1796158678" Name="DIAG_CLASSE_SS" Objects="153" Symbols="34" Target="Java" TargetLink="Reference" Type="{18112060-1A4B-11D1-83D9-444553540000}" signature="CLD_OBJECT_MODEL" version="15.1.0.2850"?>
<!-- Veuillez ne pas modifier ce fichier -->

<Model xmlns:a="attribute" xmlns:c="collection" xmlns:o="object">

<o:RootObject Id="o1">
<c:Children>
<o:Model Id="o2">
<a:ObjectID>F0E7745F-6758-4B6F-8680-DD65FD512ED8</a:ObjectID>
<a:Name>DIAG_CLASSE_SS</a:Name>
<a:Code>DIAG_CLASSE_SS</a:Code>
<a:CreationDate>1794325771</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624925</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:PackageOptionsText>[FolderOptions]

[FolderOptions\Class Diagram Objects]
GenerationCheckModel=Yes
GenerationPath=
GenerationOptions=
GenerationTasks=
GenerationTargets=
GenerationSelections=</a:PackageOptionsText>
<a:ModelOptionsText>[ModelOptions]

[ModelOptions\Cld]
CaseSensitive=Yes
DisplayName=Yes
EnableTrans=Yes
EnableRequirements=No
ShowClss=No
DeftAttr=int
DeftMthd=int
DeftParm=int
DeftCont=java.util.Collection
DomnDttp=Yes
DomnChck=No
DomnRule=No
SupportDelay=No
PreviewEditable=Yes
AutoRealize=No
DttpFullName=Yes
DeftClssAttrVisi=private
VBNetPreprocessingSymbols=
CSharpPreprocessingSymbols=

[ModelOptions\Cld\NamingOptionsTemplates]

[ModelOptions\Cld\ClssNamingOptions]

[ModelOptions\Cld\ClssNamingOptions\CLDPCKG]

[ModelOptions\Cld\ClssNamingOptions\CLDPCKG\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,firstLowerWord)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDPCKG\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDDOMN]

[ModelOptions\Cld\ClssNamingOptions\CLDDOMN\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDDOMN\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDCLASS]

[ModelOptions\Cld\ClssNamingOptions\CLDCLASS\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,FirstUpperChar)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDCLASS\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDINTF]

[ModelOptions\Cld\ClssNamingOptions\CLDINTF\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,FirstUpperChar)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDINTF\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\UCDACTR]

[ModelOptions\Cld\ClssNamingOptions\UCDACTR\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\UCDACTR\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\UCDUCAS]

[ModelOptions\Cld\ClssNamingOptions\UCDUCAS\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\UCDUCAS\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\SQDOBJT]

[ModelOptions\Cld\ClssNamingOptions\SQDOBJT\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\SQDOBJT\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\SQDMSSG]

[ModelOptions\Cld\ClssNamingOptions\SQDMSSG\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\SQDMSSG\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CPDCOMP]

[ModelOptions\Cld\ClssNamingOptions\CPDCOMP\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,FirstUpperChar)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CPDCOMP\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDATTR]

[ModelOptions\Cld\ClssNamingOptions\CLDATTR\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,firstLowerWord)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDATTR\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDMETHOD]

[ModelOptions\Cld\ClssNamingOptions\CLDMETHOD\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,firstLowerWord)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDMETHOD\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDPARM]

[ModelOptions\Cld\ClssNamingOptions\CLDPARM\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,firstLowerWord)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDPARM\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMPORT]

[ModelOptions\Cld\ClssNamingOptions\OOMPORT\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMPORT\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMPART]

[ModelOptions\Cld\ClssNamingOptions\OOMPART\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMPART\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDASSC]

[ModelOptions\Cld\ClssNamingOptions\CLDASSC\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,,,firstLowerWord)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\CLDASSC\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\UCDASSC]

[ModelOptions\Cld\ClssNamingOptions\UCDASSC\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\UCDASSC\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\GNRLLINK]

[ModelOptions\Cld\ClssNamingOptions\GNRLLINK\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\GNRLLINK\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\RQLINK]

[ModelOptions\Cld\ClssNamingOptions\RQLINK\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\RQLINK\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\RLZSLINK]

[ModelOptions\Cld\ClssNamingOptions\RLZSLINK\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\RLZSLINK\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DEPDLINK]

[ModelOptions\Cld\ClssNamingOptions\DEPDLINK\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DEPDLINK\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMACTV]

[ModelOptions\Cld\ClssNamingOptions\OOMACTV\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMACTV\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\ACDOBST]

[ModelOptions\Cld\ClssNamingOptions\ACDOBST\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\ACDOBST\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\STAT]

[ModelOptions\Cld\ClssNamingOptions\STAT\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\STAT\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DPDNODE]

[ModelOptions\Cld\ClssNamingOptions\DPDNODE\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DPDNODE\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DPDCMPI]

[ModelOptions\Cld\ClssNamingOptions\DPDCMPI\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DPDCMPI\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DPDASSC]

[ModelOptions\Cld\ClssNamingOptions\DPDASSC\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DPDASSC\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMVAR]

[ModelOptions\Cld\ClssNamingOptions\OOMVAR\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\OOMVAR\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\FILO]

[ModelOptions\Cld\ClssNamingOptions\FILO\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=&quot;\/:*?&lt;&gt;|&quot;
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\FILO\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_. &quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\FRMEOBJ]

[ModelOptions\Cld\ClssNamingOptions\FRMEOBJ\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\FRMEOBJ\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\FRMELNK]

[ModelOptions\Cld\ClssNamingOptions\FRMELNK\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\FRMELNK\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DefaultClass]

[ModelOptions\Cld\ClssNamingOptions\DefaultClass\Name]
Template=
MaxLen=254
Case=M
ValidChar=
InvldChar=
AllValid=Yes
NoAccent=No
DefaultChar=_
Script=.convert_name(%Name%,&quot;_&quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Cld\ClssNamingOptions\DefaultClass\Code]
Template=
MaxLen=254
Case=M
ValidChar=&#39;a&#39;-&#39;z&#39;,&#39;A&#39;-&#39;Z&#39;,&#39;0&#39;-&#39;9&#39;,&quot;_&quot;
InvldChar=&quot; &#39;(.)+=*/&quot;
AllValid=Yes
NoAccent=Yes
DefaultChar=_
Script=.convert_code(%Code%,&quot; &quot;)
ConvTable=
ConvTablePath=%_HOME%\Fichiers de ressources\Tables de conversion

[ModelOptions\Generate]

[ModelOptions\Generate\Cdm]
CheckModel=Yes
SaveLinks=Yes
NameToCode=No
Notation=2

[ModelOptions\Generate\Pdm]
CheckModel=Yes
SaveLinks=Yes
ORMapping=No
NameToCode=No
BuildTrgr=No
TablePrefix=
RefrUpdRule=RESTRICT
RefrDelRule=RESTRICT
IndxPKName=%TABLE%_PK
IndxAKName=%TABLE%_AK
IndxFKName=%REFR%_FK
IndxThreshold=
ColnFKName=%.3:PARENT%_%COLUMN%
ColnFKNameUse=No

[ModelOptions\Generate\Xsm]
CheckModel=Yes
SaveLinks=Yes
ORMapping=No
NameToCode=No</a:ModelOptionsText>
<c:ObjectLanguage>
<o:Shortcut Id="o3">
<a:ObjectID>42D9BED2-8CEF-4A9F-A671-701DDA3CC096</a:ObjectID>
<a:Name>Java</a:Name>
<a:Code>Java</a:Code>
<a:CreationDate>1794325770</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794325770</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:TargetStereotype/>
<a:TargetID>0DEDDB90-46E2-45A0-886E-411709DA0DC9</a:TargetID>
<a:TargetClassID>1811206C-1A4B-11D1-83D9-444553540000</a:TargetClassID>
</o:Shortcut>
</c:ObjectLanguage>
<c:ExtendedModelDefinitions>
<o:Shortcut Id="o4">
<a:ObjectID>0F8852AF-007F-4213-9F52-2B4792C3E833</a:ObjectID>
<a:Name>WSDL for Java</a:Name>
<a:Code>WSDLJava</a:Code>
<a:CreationDate>1794325771</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794325771</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:TargetStereotype/>
<a:TargetID>C8F5F7B2-CF9D-4E98-8301-959BB6E86C8A</a:TargetID>
<a:TargetClassID>186C8AC3-D3DC-11D3-881C-00508B03C75C</a:TargetClassID>
</o:Shortcut>
</c:ExtendedModelDefinitions>
<c:ClassDiagrams>
<o:ClassDiagram Id="o5">
<a:ObjectID>23C19CB3-C6FB-4595-B104-DD2E8B29D681</a:ObjectID>
<a:Name>DiagrammeClasses_1</a:Name>
<a:Code>DiagrammeClasses_1</a:Code>
<a:CreationDate>1794325771</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795623515</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DisplayPreferences>[DisplayPreferences]

[DisplayPreferences\CLD]

[DisplayPreferences\General]
Adjust to text=Yes
Snap Grid=No
Constrain Labels=Yes
Display Grid=No
Show Page Delimiter=Yes
Grid size=800
Graphic unit=2
Window color=255 255 255
Background image=
Background mode=8
Watermark image=
Watermark mode=8
Show watermark on screen=No
Gradient mode=0
Gradient end color=255 255 255
Show Swimlane=No
SwimlaneVert=Yes
TreeVert=No
CompDark=0

[DisplayPreferences\Object]
Mode=2
Trunc Length=40
Word Length=40
Word Text=!&quot;&quot;#$%&amp;&#39;()*+,-./:;&lt;=&gt;?@[\]^_`{|}~
Shortcut IntIcon=Yes
Shortcut IntLoct=Yes
Shortcut IntFullPath=No
Shortcut IntLastPackage=Yes
Shortcut ExtIcon=Yes
Shortcut ExtLoct=No
Shortcut ExtFullPath=No
Shortcut ExtLastPackage=Yes
Shortcut ExtIncludeModl=Yes
EObjShowStrn=Yes
ExtendedObject.Comment=No
ExtendedObject.IconPicture=No
ExtendedObject_SymbolLayout=&lt;Form&gt;[CRLF] &lt;StandardAttribute Name=&quot;Stéréotype&quot; Attribute=&quot;Stereotype&quot; Prefix=&quot;&amp;lt;&amp;lt;&quot; Suffix=&quot;&amp;gt;&amp;gt;&quot; Alignment=&quot;CNTR&quot; Caption=&quot;&quot; Mandatory=&quot;No&quot; /&gt;[CRLF] &lt;StandardAttribute Name=&quot;Nom de l&amp;#39;objet&quot; Attribute=&quot;DisplayName&quot; Prefix=&quot;&quot; Suffix=&quot;&quot; Alignment=&quot;CNTR&quot; Caption=&quot;&quot; Mandatory=&quot;Yes&quot; /&gt;[CRLF] &lt;Separator Name=&quot;Séparateur&quot; /&gt;[CRLF] &lt;StandardAttribute Name=&quot;Commentaire&quot; Attribute=&quot;Comment&quot; Prefix=&quot;&quot; Suffix=&quot;&quot; Alignment=&quot;LEFT&quot; Caption=&quot;&quot; Mandatory=&quot;No&quot; /&gt;[CRLF] &lt;StandardAttribute Name=&quot;Icône&quot; Attribute=&quot;IconPicture&quot; Prefix=&quot;&quot; Suffix=&quot;&quot; Alignment=&quot;CNTR&quot; Caption=&quot;&quot; Mandatory=&quot;Yes&quot; /&gt;[CRLF]&lt;/Form&gt;
ELnkShowStrn=Yes
ELnkShowName=Yes
ExtendedLink_SymbolLayout=&lt;Form&gt;[CRLF] &lt;Form Name=&quot;Centre&quot; &gt;[CRLF]  &lt;StandardAttribute Name=&quot;Stéréotype&quot; Attribute=&quot;Stereotype&quot; Prefix=&quot;&amp;lt;&amp;lt;&quot; Suffix=&quot;&amp;gt;&amp;gt;&quot; Caption=&quot;&quot; Mandatory=&quot;No&quot; /&gt;[CRLF]  &lt;StandardAttribute Name=&quot;Nom&quot; Attribute=&quot;DisplayName&quot; Prefix=&quot;&quot; Suffix=&quot;&quot; Caption=&quot;&quot; Mandatory=&quot;No&quot; /&gt;[CRLF] &lt;/Form&gt;[CRLF] &lt;Form Name=&quot;Source&quot; &gt;[CRLF] &lt;/Form&gt;[CRLF] &lt;Form Name=&quot;Destination&quot; &gt;[CRLF] &lt;/Form&gt;[CRLF]&lt;/Form&gt;
FileObject.Stereotype=No
FileObject.DisplayName=Yes
FileObject.LocationOrName=No
FileObject.IconPicture=No
FileObject.IconMode=Yes
FileObject_SymbolLayout=&lt;Form&gt;[CRLF] &lt;StandardAttribute Name=&quot;Stéréotype&quot; Attribute=&quot;Stereotype&quot; Prefix=&quot;&amp;lt;&amp;lt;&quot; Suffix=&quot;&amp;gt;&amp;gt;&quot; Alignment=&quot;CNTR&quot; Caption=&quot;&quot; Mandatory=&quot;No&quot; /&gt;[CRLF] &lt;ExclusiveChoice Name=&quot;Choix exclusif&quot; Mandatory=&quot;Yes&quot; Display=&quot;HorizontalRadios&quot; &gt;[CRLF]  &lt;StandardAttribute Name=&quot;Nom&quot; Attribute=&quot;DisplayName&quot; Prefix=&quot;&quot; Suffix=&quot;&quot; Alignment=&quot;CNTR&quot; Caption=&quot;&quot; Mandatory=&quot;No&quot; /&gt;[CRLF]  &lt;StandardAttribute Name=&quot;Emplacement&quot; Attribute=&quot;LocationOrName&quot; Prefix=&quot;&quot; Suffix=&quot;&quot; Alignment=&quot;CNTR&quot; Caption=&quot;&quot; Mandatory=&quot;No&quot; /&gt;[CRLF] &lt;/ExclusiveChoice&gt;[CRLF] &lt;StandardAttribute Name=&quot;Icône&quot; Attribute=&quot;IconPicture&quot; Prefix=&quot;&quot; Suffix=&quot;&quot; Alignment=&quot;CNTR&quot; Caption=&quot;&quot; Mandatory=&quot;Yes&quot; /&gt;[CRLF]&lt;/Form&gt;
PckgShowStrn=Yes
Package.Comment=No
Package.IconPicture=No
Package_SymbolLayout=
Display Model Version=Yes
Class.IconPicture=No
Class_SymbolLayout=
Interface.IconPicture=No
Interface_SymbolLayout=
Port.IconPicture=No
Port_SymbolLayout=
ClssShowSttr=Yes
Class.Comment=No
ClssShowCntr=Yes
ClssShowAttr=Yes
ClssAttrTrun=No
ClssAttrMax=3
ClssShowMthd=Yes
ClssMthdTrun=No
ClssMthdMax=3
ClssShowInnr=Yes
IntfShowSttr=Yes
Interface.Comment=No
IntfShowAttr=Yes
IntfAttrTrun=No
IntfAttrMax=3
IntfShowMthd=Yes
IntfMthdTrun=No
IntfMthdMax=3
IntfShowCntr=Yes
IntfShowInnr=Yes
PortShowName=Yes
PortShowType=No
PortShowMult=No
AttrShowVisi=Yes
AttrVisiFmt=1
AttrShowStrn=Yes
AttrShowDttp=Yes
AttrShowDomn=No
AttrShowInit=Yes
MthdShowVisi=Yes
MthdVisiFmt=1
MthdShowStrn=Yes
MthdShowRttp=Yes
MthdShowParm=Yes
AsscShowName=Yes
AsscShowCntr=Yes
AsscShowRole=Yes
AsscShowOrdr=Yes
AsscShowMult=Yes
AsscMultStr=Yes
AsscShowStrn=No
GnrlShowName=No
GnrlShowStrn=Yes
GnrlShowCntr=Yes
RlzsShowName=No
RlzsShowStrn=Yes
RlzsShowCntr=Yes
DepdShowName=No
DepdShowStrn=Yes
DepdShowCntr=Yes
RqlkShowName=No
RqlkShowStrn=Yes
RqlkShowCntr=Yes

[DisplayPreferences\Symbol]

[DisplayPreferences\Symbol\FRMEOBJ]
STRNFont=Arial,8,N
STRNFont color=0 0 0
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
LABLFont=Arial,8,N
LABLFont color=0 0 0
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Width=6000
Height=2000
Brush color=255 255 255
Fill Color=Yes
Brush style=6
Brush bitmap mode=12
Brush gradient mode=64
Brush gradient color=192 192 192
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 255 128 128
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\FRMELNK]
CENTERFont=Arial,8,N
CENTERFont color=0 0 0
Line style=1
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Brush color=255 255 255
Fill Color=Yes
Brush style=1
Brush bitmap mode=12
Brush gradient mode=0
Brush gradient color=118 118 118
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 128 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\FILO]
OBJSTRNFont=Arial,8,N
OBJSTRNFont color=0 0 0
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
LCNMFont=Arial,8,N
LCNMFont color=0 0 0
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Width=4800
Height=3600
Brush color=255 255 255
Fill Color=Yes
Brush style=1
Brush bitmap mode=12
Brush gradient mode=0
Brush gradient color=118 118 118
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 0 0 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\CLDPCKG]
STRNFont=Arial,8,N
STRNFont color=0 0 0
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
LABLFont=Arial,8,N
LABLFont color=0 0 0
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Width=4800
Height=3600
Brush color=255 255 192
Fill Color=Yes
Brush style=6
Brush bitmap mode=12
Brush gradient mode=65
Brush gradient color=255 255 255
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 178 178 178
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\CLDCLASS]
STRNFont=Arial,8,N
STRNFont color=0 0 0
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
CNTRFont=Arial,8,N
CNTRFont color=0 0 0
AttributesFont=Arial,8,N
AttributesFont color=0 0 0
ClassPrimaryAttributeFont=Arial,8,U
ClassPrimaryAttributeFont color=0 0 0
OperationsFont=Arial,8,N
OperationsFont color=0 0 0
InnerClassifiersFont=Arial,8,N
InnerClassifiersFont color=0 0 0
LABLFont=Arial,8,N
LABLFont color=0 0 0
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Width=4800
Height=3600
Brush color=174 228 255
Fill Color=Yes
Brush style=6
Brush bitmap mode=12
Brush gradient mode=65
Brush gradient color=255 255 255
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 0 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\CLDINTF]
STRNFont=Arial,8,N
STRNFont color=0 0 0
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
CNTRFont=Arial,8,N
CNTRFont color=0 0 0
AttributesFont=Arial,8,N
AttributesFont color=0 0 0
OperationsFont=Arial,8,N
OperationsFont color=0 0 0
InnerClassifiersFont=Arial,8,N
InnerClassifiersFont color=0 0 0
LABLFont=Arial,8,N
LABLFont color=0 0 0
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Width=4800
Height=3600
Brush color=208 208 255
Fill Color=Yes
Brush style=6
Brush bitmap mode=12
Brush gradient mode=65
Brush gradient color=255 255 255
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 128 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\OOMPORT]
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
AutoAdjustToText=No
Keep aspect=No
Keep center=No
Keep size=No
Width=800
Height=800
Brush color=174 228 255
Fill Color=Yes
Brush style=6
Brush bitmap mode=12
Brush gradient mode=65
Brush gradient color=255 255 255
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 0 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\CLDASSC]
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
MULAFont=Arial,8,N
MULAFont color=0 0 0
Line style=1
Pen=1 0 0 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\INNERLINK]
Line style=1
Pen=1 0 0 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\CLDACLK]
Line style=1
Pen=2 0 0 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\GNRLLINK]
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
Line style=1
Pen=1 0 128 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\RLZSLINK]
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
Line style=1
Pen=3 0 128 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\RQLINK]
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
Line style=1
Pen=1 0 128 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\DEPDLINK]
DISPNAMEFont=Arial,8,N
DISPNAMEFont color=0 0 0
Line style=1
Pen=2 0 128 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\USRDEPD]
OBJXSTRFont=Arial,8,N
OBJXSTRFont color=0 0 0
Line style=1
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Brush color=255 255 255
Fill Color=Yes
Brush style=1
Brush bitmap mode=12
Brush gradient mode=0
Brush gradient color=118 118 118
Brush background image=
Custom shape=
Custom text mode=0
Pen=2 0 128 128 255
Shadow color=192 192 192
Shadow=0

[DisplayPreferences\Symbol\Free Symbol]
Free TextFont=Arial,8,N
Free TextFont color=0 0 0
Line style=0
AutoAdjustToText=Yes
Keep aspect=No
Keep center=No
Keep size=No
Brush color=255 255 255
Fill Color=Yes
Brush style=1
Brush bitmap mode=12
Brush gradient mode=0
Brush gradient color=118 118 118
Brush background image=
Custom shape=
Custom text mode=0
Pen=1 0 0 0 255
Shadow color=192 192 192
Shadow=0</a:DisplayPreferences>
<a:PaperSize>(8268, 11693)</a:PaperSize>
<a:PageMargins>((315,354), (433,354))</a:PageMargins>
<a:PageOrientation>1</a:PageOrientation>
<a:PaperSource>15</a:PaperSource>
<c:Symbols>
<o:GeneralizationSymbol Id="o6">
<a:CreationDate>1794334009</a:CreationDate>
<a:ModificationDate>1795625097</a:ModificationDate>
<a:Rect>((-21832,9470), (-849,21348))</a:Rect>
<a:ListOfPoints>((-849,9470),(-21832,9470),(-21832,21348))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>7</a:ArrowStyle>
<a:LineColor>16744576</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,8,N</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o7"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o8"/>
</c:DestinationSymbol>
<c:Object>
<o:Generalization Ref="o9"/>
</c:Object>
</o:GeneralizationSymbol>
<o:AssociationSymbol Id="o10">
<a:CreationDate>1794334447</a:CreationDate>
<a:ModificationDate>1795607818</a:ModificationDate>
<a:Rect>((7229,2714), (33171,11913))</a:Rect>
<a:ListOfPoints>((7229,10626),(18797,10626),(18797,4001),(33171,4001))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o7"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o11"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o12"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o13">
<a:CreationDate>1794334449</a:CreationDate>
<a:ModificationDate>1795607662</a:ModificationDate>
<a:Rect>((4227,9849), (26461,20122))</a:Rect>
<a:ListOfPoints>((6552,9849),(6552,19422),(26461,19422))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o7"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o14"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o15"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o16">
<a:CreationDate>1794334801</a:CreationDate>
<a:ModificationDate>1795624575</a:ModificationDate>
<a:CenterTextOffset>(-908, -91)</a:CenterTextOffset>
<a:Rect>((-72964,-9605), (-49928,-6288))</a:Rect>
<a:ListOfPoints>((-49928,-6289),(-63817,-6289),(-63817,-9605),(-72964,-9605))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>14</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o17"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o18"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o19"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o20">
<a:CreationDate>1794334803</a:CreationDate>
<a:ModificationDate>1795624559</a:ModificationDate>
<a:CenterTextOffset>(483, 1974)</a:CenterTextOffset>
<a:SourceTextOffset>(388, 700)</a:SourceTextOffset>
<a:DestinationTextOffset>(-187, -587)</a:DestinationTextOffset>
<a:Rect>((-39812,-6573), (-18397,-3806))</a:Rect>
<a:ListOfPoints>((-39812,-6355),(-31690,-6355),(-31690,-5287),(-18397,-5287))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o17"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o21"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o22"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o23">
<a:CreationDate>1794334805</a:CreationDate>
<a:ModificationDate>1795607804</a:ModificationDate>
<a:CenterTextOffset>(816, -636)</a:CenterTextOffset>
<a:Rect>((-5791,-10675), (20845,-4735))</a:Rect>
<a:ListOfPoints>((-5791,-6023),(5487,-6023),(5487,-9389),(20845,-9389))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o21"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o24"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o25"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o26">
<a:CreationDate>1794335025</a:CreationDate>
<a:ModificationDate>1795624540</a:ModificationDate>
<a:Rect>((-49177,-29081), (-14662,-11899))</a:Rect>
<a:ListOfPoints>((-46402,-29081),(-46402,-12599),(-14662,-12599))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o27"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o21"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o28"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o29">
<a:CreationDate>1794335106</a:CreationDate>
<a:ModificationDate>1795624532</a:ModificationDate>
<a:SourceTextOffset>(1088, 212)</a:SourceTextOffset>
<a:Rect>((-26210,-26895), (-18432,-9259))</a:Rect>
<a:ListOfPoints>((-24165,-26895),(-24165,-18689),(-21206,-18689),(-21206,-9259))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o30"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o21"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o31"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o32">
<a:CreationDate>1794335242</a:CreationDate>
<a:ModificationDate>1795624536</a:ModificationDate>
<a:CenterTextOffset>(941, 2365)</a:CenterTextOffset>
<a:SourceTextOffset>(1238, -88)</a:SourceTextOffset>
<a:Rect>((-17100,-30284), (-6826,-12995))</a:Rect>
<a:ListOfPoints>((-11388,-30284),(-12904,-30284),(-12904,-12995))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o30"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o21"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o33"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o34">
<a:CreationDate>1794335342</a:CreationDate>
<a:ModificationDate>1795607730</a:ModificationDate>
<a:Rect>((-15384,-36758), (13478,-28844))</a:Rect>
<a:ListOfPoints>((-15384,-35399),(10553,-35399),(10553,-28844))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>3584</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o30"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o35"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o36"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o37">
<a:CreationDate>1794335751</a:CreationDate>
<a:ModificationDate>1795608031</a:ModificationDate>
<a:CenterTextOffset>(-181, -1361)</a:CenterTextOffset>
<a:Rect>((1634,-9377), (17946,5101))</a:Rect>
<a:ListOfPoints>((15427,-9377),(15427,3814),(1634,3814))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o24"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o7"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o38"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o39">
<a:CreationDate>1795003238</a:CreationDate>
<a:ModificationDate>1796158678</a:ModificationDate>
<a:DestinationTextOffset>(-1196, -133)</a:DestinationTextOffset>
<a:Rect>((-48730,-2402), (-29609,16691))</a:Rect>
<a:ListOfPoints>((-46180,-2402),(-46180,6141),(-30438,6141),(-30438,16691))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o17"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o8"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o40"/>
</c:Object>
</o:AssociationSymbol>
<o:AssociationSymbol Id="o41">
<a:CreationDate>1795003244</a:CreationDate>
<a:ModificationDate>1795607804</a:ModificationDate>
<a:Rect>((-20160,-1586), (-13088,21301))</a:Rect>
<a:ListOfPoints>((-17985,-1586),(-17985,4731),(-15450,4731),(-15450,21301))</a:ListOfPoints>
<a:CornerStyle>1</a:CornerStyle>
<a:ArrowStyle>0</a:ArrowStyle>
<a:LineColor>16744448</a:LineColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>DISPNAME 0 Arial,11,B
MULA 0 Arial,11,B</a:FontList>
<c:SourceSymbol>
<o:ClassSymbol Ref="o21"/>
</c:SourceSymbol>
<c:DestinationSymbol>
<o:ClassSymbol Ref="o8"/>
</c:DestinationSymbol>
<c:Object>
<o:Association Ref="o42"/>
</c:Object>
</o:AssociationSymbol>
<o:ClassSymbol Id="o8">
<a:CreationDate>1794325782</a:CreationDate>
<a:ModificationDate>1795607651</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-30527,15804), (-12401,29900))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o43"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o7">
<a:CreationDate>1794325785</a:CreationDate>
<a:ModificationDate>1795607662</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-8621,3785), (8783,11881))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o44"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o14">
<a:CreationDate>1794327518</a:CreationDate>
<a:ModificationDate>1795607651</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((21100,15195), (34900,24493))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o45"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o11">
<a:CreationDate>1794327521</a:CreationDate>
<a:ModificationDate>1795624607</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((29621,-282), (44081,7816))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o46"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o18">
<a:CreationDate>1794327831</a:CreationDate>
<a:ModificationDate>1795624572</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-91919,-18305), (-72171,-3007))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o47"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o17">
<a:CreationDate>1794327833</a:CreationDate>
<a:ModificationDate>1795624544</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-55292,-10428), (-36548,-2332))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o48"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o21">
<a:CreationDate>1794327834</a:CreationDate>
<a:ModificationDate>1795607804</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-24187,-13031), (-4207,-1335))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o49"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o24">
<a:CreationDate>1794328416</a:CreationDate>
<a:ModificationDate>1795607651</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((13171,-14316), (29673,-6220))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o50"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o27">
<a:CreationDate>1794328809</a:CreationDate>
<a:ModificationDate>1795607715</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-60745,-36925), (-41153,-26427))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o51"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o30">
<a:CreationDate>1794328810</a:CreationDate>
<a:ModificationDate>1795607717</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-33510,-40852), (-11368,-26756))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o52"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o35">
<a:CreationDate>1794328811</a:CreationDate>
<a:ModificationDate>1795607651</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((175,-28896), (14129,-20798))</a:Rect>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<c:Object>
<o:Class Ref="o53"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o54">
<a:CreationDate>1794938733</a:CreationDate>
<a:ModificationDate>1795624458</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-66118,-55685), (-49536,-49235))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o55"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o56">
<a:CreationDate>1794938736</a:CreationDate>
<a:ModificationDate>1795608001</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((11582,-57359), (27594,-48393))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o57"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o58">
<a:CreationDate>1794938737</a:CreationDate>
<a:ModificationDate>1795624527</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((33721,-56960), (55945,-49028))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o59"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o60">
<a:CreationDate>1794938741</a:CreationDate>
<a:ModificationDate>1795607948</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-41573,-59096), (-23835,-47980))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o61"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o62">
<a:CreationDate>1795016704</a:CreationDate>
<a:ModificationDate>1795607996</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-17311,-56760), (2153,-48744))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,11,B
Operations 0 Arial,11,B
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o63"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o64">
<a:CreationDate>1795623512</a:CreationDate>
<a:ModificationDate>1795624471</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-69899,-75251), (-47139,-67763))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,8,U
Operations 0 Arial,8,N
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o65"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o66">
<a:CreationDate>1795623513</a:CreationDate>
<a:ModificationDate>1795624479</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-42257,-75054), (-25951,-67764))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,8,U
Operations 0 Arial,8,N
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o67"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o68">
<a:CreationDate>1795623514</a:CreationDate>
<a:ModificationDate>1795624490</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((-20535,-74220), (-3391,-67564))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,8,U
Operations 0 Arial,8,N
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o69"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o70">
<a:CreationDate>1795623515</a:CreationDate>
<a:ModificationDate>1795624509</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((1335,-74654), (18171,-68064))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,8,U
Operations 0 Arial,8,N
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o71"/>
</c:Object>
</o:ClassSymbol>
<o:ClassSymbol Id="o72">
<a:CreationDate>1795623515</a:CreationDate>
<a:ModificationDate>1795624523</a:ModificationDate>
<a:IconMode>-1</a:IconMode>
<a:Rect>((23930,-75786), (42170,-65668))</a:Rect>
<a:AutoAdjustToText>0</a:AutoAdjustToText>
<a:LineColor>16744448</a:LineColor>
<a:FillColor>16770222</a:FillColor>
<a:ShadowColor>12632256</a:ShadowColor>
<a:FontList>STRN 0 Arial,11,B
DISPNAME 0 Arial,11,B
CNTR 0 Arial,8,N
Attributes 0 Arial,11,B
ClassPrimaryAttribute 0 Arial,8,U
Operations 0 Arial,8,N
InnerClassifiers 0 Arial,8,N
LABL 0 Arial,8,N</a:FontList>
<a:BrushStyle>6</a:BrushStyle>
<a:GradientFillMode>65</a:GradientFillMode>
<a:GradientEndColor>16777215</a:GradientEndColor>
<a:ManuallyResized>1</a:ManuallyResized>
<c:Object>
<o:Class Ref="o73"/>
</c:Object>
</o:ClassSymbol>
</c:Symbols>
</o:ClassDiagram>
</c:ClassDiagrams>
<c:DefaultDiagram>
<o:ClassDiagram Ref="o5"/>
</c:DefaultDiagram>
<c:Classes>
<o:Class Id="o43">
<a:ObjectID>47C9A17A-2800-4B2F-8C7D-FEA857E348AC</a:ObjectID>
<a:Name>Utilisateur</a:Name>
<a:Code>Utilisateur</a:Code>
<a:CreationDate>1794325782</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624204</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o74">
<a:ObjectID>97235379-0030-4E69-B642-E705D20222B3</a:ObjectID>
<a:Name>idUtilisateur</a:Name>
<a:Code>idUtilisateur</a:Code>
<a:CreationDate>1794325791</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794325869</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o75">
<a:ObjectID>C614A658-C3AB-455B-BF90-064F7EE6253D</a:ObjectID>
<a:Name>nom</a:Name>
<a:Code>nom</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794326724</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o76">
<a:ObjectID>6E6A28E3-0E8A-4B04-8427-A59C3B319BE1</a:ObjectID>
<a:Name>prenom</a:Name>
<a:Code>prenom</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794326724</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o77">
<a:ObjectID>99FC2F6F-5DEA-4601-B6B9-FC1DAA39BAF6</a:ObjectID>
<a:Name>email</a:Name>
<a:Code>email</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794326724</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o78">
<a:ObjectID>C6053F80-19C6-4A6D-9C7F-B72CEA2A6223</a:ObjectID>
<a:Name>telephone</a:Name>
<a:Code>telephone</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794326724</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o79">
<a:ObjectID>E379C109-FE6C-414B-A98A-783A002EC25D</a:ObjectID>
<a:Name>motDePasse</a:Name>
<a:Code>motDePasse</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794326724</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o80">
<a:ObjectID>A3EFD256-E259-42A4-BCA1-7EEF32361D91</a:ObjectID>
<a:Name>role</a:Name>
<a:Code>role</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795372505</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>RoleUtilisateur</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o63"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o81">
<a:ObjectID>67CC419D-E84A-4989-B1F2-CFB0AE2F57DD</a:ObjectID>
<a:Name>dateCreation</a:Name>
<a:Code>dateCreation</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794326724</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Operations>
<o:Operation Id="o82">
<a:ObjectID>1A58C6C7-2C8A-4502-90BA-7B8E672D92B1</a:ObjectID>
<a:Name>seConnecter</a:Name>
<a:Code>seConnecter</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794933359</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>boolean</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
<o:Operation Id="o83">
<a:ObjectID>57E62202-FA98-4A6F-8D6E-38EB4CB2143D</a:ObjectID>
<a:Name>seDeconnecter</a:Name>
<a:Code>seDeconnecter</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794326895</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
</c:Operations>
<c:Identifiers>
<o:Identifier Id="o84">
<a:ObjectID>33591918-EAFE-4334-B9EA-F7B3B182359C</a:ObjectID>
<a:Name>idUtilisateur</a:Name>
<a:Code>idUtilisateur</a:Code>
<a:CreationDate>1794325864</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794325869</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o74"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o84"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o44">
<a:ObjectID>7C46DCF0-8FF9-4F8D-8D3E-CD30595875CC</a:ObjectID>
<a:Name>Medecin</a:Name>
<a:Code>Medecin</a:Code>
<a:CreationDate>1794325785</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335809</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o85">
<a:ObjectID>BF81E6A8-5886-4431-9A3F-0F06B162B6FF</a:ObjectID>
<a:Name>titre</a:Name>
<a:Code>titre</a:Code>
<a:CreationDate>1794327219</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327433</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o86">
<a:ObjectID>7D2DC6A8-67E0-4B98-8A23-2837691298C5</a:ObjectID>
<a:Name>numeroOrdre</a:Name>
<a:Code>numeroOrdre</a:Code>
<a:CreationDate>1794327219</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327433</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o87">
<a:ObjectID>9207EAEE-B57A-4BC6-BD13-F54694F78B40</a:ObjectID>
<a:Name>dureeConsultation</a:Name>
<a:Code>dureeConsultation</a:Code>
<a:CreationDate>1794327219</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327433</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Operations>
<o:Operation Id="o88">
<a:ObjectID>0188982E-94C3-4150-98FF-FF9D93E64275</a:ObjectID>
<a:Name>gererDisponibilite</a:Name>
<a:Code>gererDisponibilite</a:Code>
<a:CreationDate>1794327219</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794933381</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
<o:Operation Id="o89">
<a:ObjectID>A6D3FBF9-54BA-4BA1-B228-4ED7F248C57D</a:ObjectID>
<a:Name>realiserConsultation</a:Name>
<a:Code>realiserConsultation</a:Code>
<a:CreationDate>1794327219</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327433</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
</c:Operations>
</o:Class>
<o:Class Id="o45">
<a:ObjectID>25D788D8-ECF8-4A7A-BA66-7F36E656A184</a:ObjectID>
<a:Name>Specialite</a:Name>
<a:Code>Specialite</a:Code>
<a:CreationDate>1794327518</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334541</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o90">
<a:ObjectID>BEA39932-E9BD-4D60-925A-4BB13866D59C</a:ObjectID>
<a:Name>idSpecialite</a:Name>
<a:Code>idSpecialite</a:Code>
<a:CreationDate>1794327537</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327654</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o91">
<a:ObjectID>898371E0-A636-4730-A9A0-2E15A3A0EBDA</a:ObjectID>
<a:Name>libelle</a:Name>
<a:Code>libelle</a:Code>
<a:CreationDate>1794327537</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327649</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o92">
<a:ObjectID>0E3A0261-CCF4-4A0D-8E21-7501B1FEC295</a:ObjectID>
<a:Name>description</a:Name>
<a:Code>description</a:Code>
<a:CreationDate>1794327537</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327649</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o93">
<a:ObjectID>C11CF175-0424-42F1-9F61-2CEA93E61E14</a:ObjectID>
<a:Name>sensible</a:Name>
<a:Code>sensible</a:Code>
<a:CreationDate>1794327537</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327649</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>boolean</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o94">
<a:ObjectID>3FDFB06F-286D-4195-AB57-C0500705A46D</a:ObjectID>
<a:Name>active</a:Name>
<a:Code>active</a:Code>
<a:CreationDate>1794327537</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327649</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>boolean</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Identifiers>
<o:Identifier Id="o95">
<a:ObjectID>EA9F2FA6-3E0C-4F19-AEBF-EEEFA6CED9E6</a:ObjectID>
<a:Name>idSpecialite</a:Name>
<a:Code>idSpecialite</a:Code>
<a:CreationDate>1794327649</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327654</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o90"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o95"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o46">
<a:ObjectID>075F7B54-EC1B-4C90-BF47-BD32FCFA58F0</a:ObjectID>
<a:Name>Service</a:Name>
<a:Code>Service</a:Code>
<a:CreationDate>1794327521</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334738</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o96">
<a:ObjectID>C13FE757-5331-4921-A92C-021E610EBD55</a:ObjectID>
<a:Name>idService</a:Name>
<a:Code>idService</a:Code>
<a:CreationDate>1794327661</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327742</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o97">
<a:ObjectID>96B235B8-F1BB-485E-AEC0-9DEB39CDE882</a:ObjectID>
<a:Name>nom</a:Name>
<a:Code>nom</a:Code>
<a:CreationDate>1794327661</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327736</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o98">
<a:ObjectID>0CD7E08F-D99C-4391-B206-47E927BD3A32</a:ObjectID>
<a:Name>localisation</a:Name>
<a:Code>localisation</a:Code>
<a:CreationDate>1794327661</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327736</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o99">
<a:ObjectID>944DDC00-2162-48CB-A027-C744D1CC3AB0</a:ObjectID>
<a:Name>telephone</a:Name>
<a:Code>telephone</a:Code>
<a:CreationDate>1794327661</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327736</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Identifiers>
<o:Identifier Id="o100">
<a:ObjectID>D457BE31-1A6A-4300-8A8F-A3F76DBD0A40</a:ObjectID>
<a:Name>idService</a:Name>
<a:Code>idService</a:Code>
<a:CreationDate>1794327737</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794327742</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o96"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o100"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o47">
<a:ObjectID>35C6DDC1-BC91-40D7-B500-EAB87CE01A13</a:ObjectID>
<a:Name>Patient</a:Name>
<a:Code>Patient</a:Code>
<a:CreationDate>1794327831</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335497</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o101">
<a:ObjectID>5D1B12FE-76AC-499E-BCC9-01E270FB5D28</a:ObjectID>
<a:Name>idPatient</a:Name>
<a:Code>idPatient</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328036</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o102">
<a:ObjectID>89B709C0-67CE-4132-97DD-A6D676B2E87B</a:ObjectID>
<a:Name>nom</a:Name>
<a:Code>nom</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328031</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o103">
<a:ObjectID>AAAC9526-A535-47D3-937F-FC32DE9E24B3</a:ObjectID>
<a:Name>prenom</a:Name>
<a:Code>prenom</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328031</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o104">
<a:ObjectID>C28EE028-52E5-4C6B-AC7C-9F9B0244BE58</a:ObjectID>
<a:Name>dateNaissance</a:Name>
<a:Code>dateNaissance</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328031</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o105">
<a:ObjectID>2B019D1F-A23D-41AE-943C-68D31CF8B943</a:ObjectID>
<a:Name>sexe</a:Name>
<a:Code>sexe</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794938993</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Sexe</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o55"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o106">
<a:ObjectID>FD989D21-03F7-458C-8F79-A16C318ED252</a:ObjectID>
<a:Name>telephone</a:Name>
<a:Code>telephone</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328031</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o107">
<a:ObjectID>7A53ED5B-838C-48B3-8FEB-1F2D1C4F7310</a:ObjectID>
<a:Name>email</a:Name>
<a:Code>email</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328031</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o108">
<a:ObjectID>E40A74C3-BD60-4C53-AA44-0ACE621C4B29</a:ObjectID>
<a:Name>preferenceContact</a:Name>
<a:Code>preferenceContact</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794939573</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>PrefContact</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o59"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o109">
<a:ObjectID>ADA2ED6F-C98D-436A-B5E2-ABAF3D55B24B</a:ObjectID>
<a:Name>adresse</a:Name>
<a:Code>adresse</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795373192</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o110">
<a:ObjectID>147759BC-8BF4-4531-B2CE-6A2AA79CE596</a:ObjectID>
<a:Name>commune</a:Name>
<a:Code>commune</a:Code>
<a:CreationDate>1794327843</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328031</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Identifiers>
<o:Identifier Id="o111">
<a:ObjectID>5E1BC598-F16E-4896-A914-049006543449</a:ObjectID>
<a:Name>idPatient</a:Name>
<a:Code>idPatient</a:Code>
<a:CreationDate>1794328031</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328036</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o101"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o111"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o48">
<a:ObjectID>468BF4F4-F04A-45B6-B673-02E42B96ED99</a:ObjectID>
<a:Name>DossierPatient</a:Name>
<a:Code>DossierPatient</a:Code>
<a:CreationDate>1794327833</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795016999</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o112">
<a:ObjectID>82017BAB-2FCD-4FD9-8F01-ED864D6B9FC3</a:ObjectID>
<a:Name>idDossier</a:Name>
<a:Code>idDossier</a:Code>
<a:CreationDate>1794328051</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328141</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o113">
<a:ObjectID>B52056C9-B6E1-4C04-8027-FA6A54052EF8</a:ObjectID>
<a:Name>numeroDossier</a:Name>
<a:Code>numeroDossier</a:Code>
<a:CreationDate>1794328051</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328135</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o114">
<a:ObjectID>D17A05AE-5EF5-4E0A-AA13-A961EC6ACF61</a:ObjectID>
<a:Name>statut</a:Name>
<a:Code>statut</a:Code>
<a:CreationDate>1794328051</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795623887</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>StatutDossier</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o69"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o115">
<a:ObjectID>52796820-25AB-49B9-A4A7-711E301616AC</a:ObjectID>
<a:Name>dateCreation</a:Name>
<a:Code>dateCreation</a:Code>
<a:CreationDate>1794328051</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328135</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Operations>
<o:Operation Id="o116">
<a:ObjectID>35111984-87CB-4CC5-BFA8-9104F4E548E6</a:ObjectID>
<a:Name>ouvrirDossier</a:Name>
<a:Code>ouvrirDossier</a:Code>
<a:CreationDate>1795016374</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795016417</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
</c:Operations>
<c:Identifiers>
<o:Identifier Id="o117">
<a:ObjectID>233E7B31-EF1D-414C-8037-A05D59C70EBA</a:ObjectID>
<a:Name>idDossier</a:Name>
<a:Code>idDossier</a:Code>
<a:CreationDate>1794328135</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328141</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o112"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o117"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o49">
<a:ObjectID>497D02E4-8339-408F-9D51-9999FAA185A8</a:ObjectID>
<a:Name>RendezVous</a:Name>
<a:Code>RendezVous</a:Code>
<a:CreationDate>1794327834</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624204</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o118">
<a:ObjectID>42806053-0B49-44DB-AFC1-4D6A502E96A6</a:ObjectID>
<a:Name>idRDV</a:Name>
<a:Code>idRDV</a:Code>
<a:CreationDate>1794328151</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328268</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o119">
<a:ObjectID>B5FCF481-FF1E-41DB-9FF2-17BB22D1A005</a:ObjectID>
<a:Name>reference</a:Name>
<a:Code>reference</a:Code>
<a:CreationDate>1794328151</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328262</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o120">
<a:ObjectID>195E84BC-4AF6-4B73-8234-9BB792CA15DE</a:ObjectID>
<a:Name>type</a:Name>
<a:Code>type</a:Code>
<a:CreationDate>1794328151</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795623717</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>TypeRendezVous</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o65"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o121">
<a:ObjectID>3BE10997-1CBA-4431-BB15-256041A8C573</a:ObjectID>
<a:Name>statut</a:Name>
<a:Code>statut</a:Code>
<a:CreationDate>1794328151</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794939762</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>StatutRendezVous</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o61"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o122">
<a:ObjectID>725AE292-6921-4138-854D-34AFBACC43D4</a:ObjectID>
<a:Name>dateCreation</a:Name>
<a:Code>dateCreation</a:Code>
<a:CreationDate>1794328151</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328262</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Operations>
<o:Operation Id="o123">
<a:ObjectID>11E298D6-4A83-4D30-86E5-4EC4551A8BC1</a:ObjectID>
<a:Name>annuler</a:Name>
<a:Code>annuler</a:Code>
<a:CreationDate>1794329914</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329940</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
<o:Operation Id="o124">
<a:ObjectID>5E3C35C9-64E0-4EC0-9979-22B534DE29F7</a:ObjectID>
<a:Name>reporter</a:Name>
<a:Code>reporter</a:Code>
<a:CreationDate>1794329914</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329940</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
<o:Operation Id="o125">
<a:ObjectID>DD881884-48F1-4010-BDE2-5E844AD775BE</a:ObjectID>
<a:Name>enregistrer</a:Name>
<a:Code>enregistrer</a:Code>
<a:CreationDate>1795016253</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795016353</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
</c:Operations>
<c:Identifiers>
<o:Identifier Id="o126">
<a:ObjectID>04EB3F54-7B42-4DA6-9F98-98F83E689E2E</a:ObjectID>
<a:Name>idRDV</a:Name>
<a:Code>idRDV</a:Code>
<a:CreationDate>1794328262</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328268</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o118"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o126"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o50">
<a:ObjectID>22AF1B17-6EC6-4538-8FC1-D1A117A23951</a:ObjectID>
<a:Name>Creneau</a:Name>
<a:Code>Creneau</a:Code>
<a:CreationDate>1794328416</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335809</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o127">
<a:ObjectID>09734BEE-2221-42D4-A3D1-91F8F010401E</a:ObjectID>
<a:Name>idCreneau</a:Name>
<a:Code>idCreneau</a:Code>
<a:CreationDate>1794328517</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328765</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o128">
<a:ObjectID>204D8D77-8EC1-49D3-A656-5A43AC417E29</a:ObjectID>
<a:Name>debut</a:Name>
<a:Code>debut</a:Code>
<a:CreationDate>1794328517</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328760</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o129">
<a:ObjectID>0FC4571B-61FD-4F00-AA6A-2C6B75484B79</a:ObjectID>
<a:Name>fin</a:Name>
<a:Code>fin</a:Code>
<a:CreationDate>1794328517</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328760</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o130">
<a:ObjectID>E8036ABD-531C-4847-958F-A68B28EB5CEF</a:ObjectID>
<a:Name>statut</a:Name>
<a:Code>statut</a:Code>
<a:CreationDate>1794328517</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794939476</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>StatutCreneau</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o57"/>
</c:ObjectDataType>
</o:Attribute>
</c:Attributes>
<c:Operations>
<o:Operation Id="o131">
<a:ObjectID>3ABDFB5B-34A8-4B89-BBED-23730E711C62</a:ObjectID>
<a:Name>estLibre</a:Name>
<a:Code>estLibre</a:Code>
<a:CreationDate>1794329944</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329962</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>boolean</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
</c:Operations>
<c:Identifiers>
<o:Identifier Id="o132">
<a:ObjectID>9AB53401-69EF-483B-BA12-575312AD834A</a:ObjectID>
<a:Name>idCreneau</a:Name>
<a:Code>idCreneau</a:Code>
<a:CreationDate>1794328760</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794328765</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o127"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o132"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o51">
<a:ObjectID>EA6B8A26-5C1F-45BC-A55E-A47630B6A2D6</a:ObjectID>
<a:Name>Notification</a:Name>
<a:Code>Notification</a:Code>
<a:CreationDate>1794328809</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795371264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o133">
<a:ObjectID>5189AB30-EB48-4381-AFE7-3EFBCCD76393</a:ObjectID>
<a:Name>idNotification</a:Name>
<a:Code>idNotification</a:Code>
<a:CreationDate>1794328814</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795371264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<a:Multiplicity>1..1</a:Multiplicity>
</o:Attribute>
<o:Attribute Id="o134">
<a:ObjectID>4C47996E-FEF3-495C-A7BA-008705EF537A</a:ObjectID>
<a:Name>canal</a:Name>
<a:Code>canal</a:Code>
<a:CreationDate>1794328814</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624014</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>CanalNotification</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o71"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o135">
<a:ObjectID>CC92177B-4B92-4C1C-80F6-9211318E9B75</a:ObjectID>
<a:Name>type</a:Name>
<a:Code>type</a:Code>
<a:CreationDate>1794328814</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329009</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o136">
<a:ObjectID>9B2788BE-87DB-4DA8-B0FE-9393B89FCC0C</a:ObjectID>
<a:Name>sujet</a:Name>
<a:Code>sujet</a:Code>
<a:CreationDate>1794328814</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329009</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o137">
<a:ObjectID>D86AC1B0-0CB6-421D-B1E5-1D9DD3F6EB45</a:ObjectID>
<a:Name>statut</a:Name>
<a:Code>statut</a:Code>
<a:CreationDate>1794328814</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624134</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>StatutNotification</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o73"/>
</c:ObjectDataType>
</o:Attribute>
<o:Attribute Id="o138">
<a:ObjectID>8D61518D-68BD-40FC-947D-10EAF8580B19</a:ObjectID>
<a:Name>dateEnvoi</a:Name>
<a:Code>dateEnvoi</a:Code>
<a:CreationDate>1794328814</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329009</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Identifiers>
<o:Identifier Id="o139">
<a:ObjectID>50D823EA-CF7D-4383-A1E2-20249746B9A7</a:ObjectID>
<a:Name>idConsultation</a:Name>
<a:Code>idConsultation</a:Code>
<a:CreationDate>1794329009</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795371264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o133"/>
</c:Identifier.Attributes>
</o:Identifier>
<o:Identifier Id="o140">
<a:ObjectID>1A53ABA9-1F2E-4BCD-856C-17E16EB33C98</a:ObjectID>
<a:Name>idNotification</a:Name>
<a:Code>idNotification</a:Code>
<a:CreationDate>1795371243</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795371264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o133"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o140"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o52">
<a:ObjectID>D81690BB-3476-4728-B49D-A6B6477168B4</a:ObjectID>
<a:Name>Consultation</a:Name>
<a:Code>Consultation</a:Code>
<a:CreationDate>1794328810</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335436</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o141">
<a:ObjectID>E5BF4BD4-6637-45BE-94D8-52253E959027</a:ObjectID>
<a:Name>idConsultation</a:Name>
<a:Code>idConsultation</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329270</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o142">
<a:ObjectID>A7EFC36F-CE8A-4C2B-8D52-8CDD0704010A</a:ObjectID>
<a:Name>debut</a:Name>
<a:Code>debut</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o143">
<a:ObjectID>B8375CA3-7890-4569-90C8-EDB5B0EEE806</a:ObjectID>
<a:Name>fin</a:Name>
<a:Code>fin</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>Date</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o144">
<a:ObjectID>FCCEBB43-ACCF-4FC2-990D-1B2AA0E13FAC</a:ObjectID>
<a:Name>motif</a:Name>
<a:Code>motif</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o145">
<a:ObjectID>4D63EC6D-2931-466F-BCEE-B7AC9A32D4E5</a:ObjectID>
<a:Name>diagnostic</a:Name>
<a:Code>diagnostic</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o146">
<a:ObjectID>BA75847B-93BB-49DA-834E-708BC752882D</a:ObjectID>
<a:Name>traitement</a:Name>
<a:Code>traitement</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o147">
<a:ObjectID>7C921DBC-658A-4AA4-B656-6F62A0365534</a:ObjectID>
<a:Name>recommandation</a:Name>
<a:Code>recommandation</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o148">
<a:ObjectID>6565CA63-1A02-467D-A820-4D842964E0BA</a:ObjectID>
<a:Name>suiviNecessaire</a:Name>
<a:Code>suiviNecessaire</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329264</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>boolean</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o149">
<a:ObjectID>7D63D7F4-D18C-49EE-8CA0-FA67DE1BDF6F</a:ObjectID>
<a:Name>statut</a:Name>
<a:Code>statut</a:Code>
<a:CreationDate>1794329063</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795623828</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>StatutConsultation</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
<c:ObjectDataType>
<o:Class Ref="o67"/>
</c:ObjectDataType>
</o:Attribute>
</c:Attributes>
<c:Operations>
<o:Operation Id="o150">
<a:ObjectID>3BD0B371-A175-4FED-B1F2-5123F6619074</a:ObjectID>
<a:Name>cloturer</a:Name>
<a:Code>cloturer</a:Code>
<a:CreationDate>1794329515</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795371336</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:ReturnType>void</a:ReturnType>
<a:TemplateBody>%DefaultBody%</a:TemplateBody>
</o:Operation>
</c:Operations>
<c:Identifiers>
<o:Identifier Id="o151">
<a:ObjectID>235130BA-5277-4F07-B9EC-030771C6F904</a:ObjectID>
<a:Name>idConsultation</a:Name>
<a:Code>idConsultation</a:Code>
<a:CreationDate>1794329264</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329270</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o141"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o151"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o53">
<a:ObjectID>47C544D9-EA17-4257-A4CD-63515F777D30</a:ObjectID>
<a:Name>Prescription</a:Name>
<a:Code>Prescription</a:Code>
<a:CreationDate>1794328811</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335436</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o152">
<a:ObjectID>CCDA1DE6-1C35-4E4D-8714-600B2F3B6D91</a:ObjectID>
<a:Name>idPrescription</a:Name>
<a:Code>idPrescription</a:Code>
<a:CreationDate>1794329775</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329892</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>int</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o153">
<a:ObjectID>6EF59AF1-E3AE-4996-B2DB-A0049AC3826A</a:ObjectID>
<a:Name>medicament</a:Name>
<a:Code>medicament</a:Code>
<a:CreationDate>1794329775</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329887</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o154">
<a:ObjectID>812C68A1-6600-46FF-AF8A-10856A511FB2</a:ObjectID>
<a:Name>posologie</a:Name>
<a:Code>posologie</a:Code>
<a:CreationDate>1794329775</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329887</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o155">
<a:ObjectID>2D8347BA-C97B-43BD-A055-24B64A08E5FD</a:ObjectID>
<a:Name>duree</a:Name>
<a:Code>duree</a:Code>
<a:CreationDate>1794329775</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329887</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>String</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
<c:Identifiers>
<o:Identifier Id="o156">
<a:ObjectID>53996C2C-F6A4-4B0F-8516-B6B297EC7EF0</a:ObjectID>
<a:Name>idPrescription</a:Name>
<a:Code>idPrescription</a:Code>
<a:CreationDate>1794329887</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794329892</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Identifier.Attributes>
<o:Attribute Ref="o152"/>
</c:Identifier.Attributes>
</o:Identifier>
</c:Identifiers>
<c:PrimaryIdentifier>
<o:Identifier Ref="o156"/>
</c:PrimaryIdentifier>
</o:Class>
<o:Class Id="o55">
<a:ObjectID>1987DADD-A45B-4393-B6E6-DB9DAEBA92AF</a:ObjectID>
<a:Name>Sexe</a:Name>
<a:Code>Sexe</a:Code>
<a:CreationDate>1794938733</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794938993</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o157">
<a:ObjectID>C6CAC4C0-6C2E-47F1-8D24-746DBD6C4471</a:ObjectID>
<a:Name>masculin</a:Name>
<a:Code>masculin</a:Code>
<a:CreationDate>1794938762</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374581</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o158">
<a:ObjectID>1AEA8E4D-0679-4BF2-A2A8-F9E255EBE31C</a:ObjectID>
<a:Name>feminin</a:Name>
<a:Code>feminin</a:Code>
<a:CreationDate>1794938762</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374581</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o57">
<a:ObjectID>21B39F8A-0BD0-4393-A6D7-4368605D55DA</a:ObjectID>
<a:Name>StatutCreneau</a:Name>
<a:Code>StatutCreneau</a:Code>
<a:CreationDate>1794938736</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794939476</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o159">
<a:ObjectID>F357BE2B-A9B8-4891-BD99-0B6942AB1BF4</a:ObjectID>
<a:Name>libre</a:Name>
<a:Code>libre</a:Code>
<a:CreationDate>1794939385</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374606</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o160">
<a:ObjectID>AA7E0FD1-3165-4691-B591-7A9FBD5A57FE</a:ObjectID>
<a:Name>reserve</a:Name>
<a:Code>reserve</a:Code>
<a:CreationDate>1794939385</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374606</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o161">
<a:ObjectID>32724465-C21A-4871-8A93-6CAB4AEE4046</a:ObjectID>
<a:Name>bloque</a:Name>
<a:Code>bloque</a:Code>
<a:CreationDate>1794939385</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374606</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o59">
<a:ObjectID>CA39EBCA-E0A8-42E3-9C55-B1F7F91B6748</a:ObjectID>
<a:Name>PrefContact</a:Name>
<a:Code>PrefContact</a:Code>
<a:CreationDate>1794938737</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794939573</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o162">
<a:ObjectID>C7771E41-71DD-46A6-BFD8-25121559CC46</a:ObjectID>
<a:Name>appel_telephonique</a:Name>
<a:Code>appelTelephonique</a:Code>
<a:CreationDate>1794939499</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374624</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o163">
<a:ObjectID>31F2BFE1-E322-490C-88A2-EBF05856CCFB</a:ObjectID>
<a:Name>email</a:Name>
<a:Code>email</a:Code>
<a:CreationDate>1794939499</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374624</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o61">
<a:ObjectID>0BB30894-38FE-4FDD-80E6-3CEA40B1204B</a:ObjectID>
<a:Name>StatutRendezVous</a:Name>
<a:Code>StatutRendezVous</a:Code>
<a:CreationDate>1794938741</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795372998</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o164">
<a:ObjectID>6E8AA45E-B4E0-4C83-80CB-42F2E85830D3</a:ObjectID>
<a:Name>confirme</a:Name>
<a:Code>confirme</a:Code>
<a:CreationDate>1794939623</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374678</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o165">
<a:ObjectID>DC4AD48F-3942-4A60-A09F-E684F802F996</a:ObjectID>
<a:Name>arrive</a:Name>
<a:Code>arrive</a:Code>
<a:CreationDate>1794939623</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374678</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o166">
<a:ObjectID>9D5D7BD4-898B-4944-B48E-F56192217265</a:ObjectID>
<a:Name>termine</a:Name>
<a:Code>termine</a:Code>
<a:CreationDate>1794939623</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374678</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o167">
<a:ObjectID>7B76C38A-5F65-446A-8471-FF9896A98A0B</a:ObjectID>
<a:Name>absent</a:Name>
<a:Code>absent</a:Code>
<a:CreationDate>1795372852</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374678</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o168">
<a:ObjectID>867C9512-8CF9-4787-8FFB-8435FB1761D1</a:ObjectID>
<a:Name>annule</a:Name>
<a:Code>annule</a:Code>
<a:CreationDate>1795372852</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374678</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o169">
<a:ObjectID>6A4E8D44-69AD-4A8E-B9B7-5D7A2ACCFE92</a:ObjectID>
<a:Name>reporte</a:Name>
<a:Code>reporte</a:Code>
<a:CreationDate>1795372852</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374678</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o63">
<a:ObjectID>35A0DEAB-613E-440D-B4DF-E59655C795C4</a:ObjectID>
<a:Name>RoleUtilisateur</a:Name>
<a:Code>RoleUtilisateur</a:Code>
<a:CreationDate>1795016704</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795623540</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o170">
<a:ObjectID>048DB0A9-EF27-4117-B59E-006E4FFCB32A</a:ObjectID>
<a:Name>agentAccueil</a:Name>
<a:Code>agentAccueil</a:Code>
<a:CreationDate>1795016710</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374693</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o171">
<a:ObjectID>0F6CAAD6-7C47-4B7D-A3BA-24F5C06A60CA</a:ObjectID>
<a:Name>medecin</a:Name>
<a:Code>medecin</a:Code>
<a:CreationDate>1795016710</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795374693</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o172">
<a:ObjectID>23871CE9-D69A-4A58-9CF2-A070305B4194</a:ObjectID>
<a:Name>administrateur</a:Name>
<a:Code>administrateur</a:Code>
<a:CreationDate>1795623519</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795623540</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o65">
<a:ObjectID>F3B5C360-ADB3-4C8A-BB55-A5CCCC67AD0D</a:ObjectID>
<a:Name>TypeRendezVous</a:Name>
<a:Code>TypeRendezVous</a:Code>
<a:CreationDate>1795623512</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624747</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o173">
<a:ObjectID>621F1253-4847-43F6-8B5E-C039C37CB96C</a:ObjectID>
<a:Name>premiereConsultation</a:Name>
<a:Code>premiereConsultation</a:Code>
<a:CreationDate>1795623544</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624305</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o174">
<a:ObjectID>83139C7A-2903-4E84-B276-CF8CF205B24A</a:ObjectID>
<a:Name>suivi</a:Name>
<a:Code>suivi</a:Code>
<a:CreationDate>1795623544</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624355</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o175">
<a:ObjectID>A756AD1E-1974-4E5F-92D0-72B45C9EF9CC</a:ObjectID>
<a:Name>controle</a:Name>
<a:Code>controle</a:Code>
<a:CreationDate>1795623544</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624355</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o67">
<a:ObjectID>2B6BF717-EAC5-4BFF-AFF5-96FF805C0540</a:ObjectID>
<a:Name>StatutConsultation</a:Name>
<a:Code>StatutConsultation</a:Code>
<a:CreationDate>1795623513</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624758</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o176">
<a:ObjectID>5F0A2A8F-4341-463A-AA46-E88C0F70DF66</a:ObjectID>
<a:Name>enCours</a:Name>
<a:Code>enCours</a:Code>
<a:CreationDate>1795623764</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624386</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o177">
<a:ObjectID>322DC506-EFAF-4CB7-8231-967AE1CC1DC1</a:ObjectID>
<a:Name>cloturee</a:Name>
<a:Code>cloturee</a:Code>
<a:CreationDate>1795623764</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624386</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o69">
<a:ObjectID>B602DB1B-A8C8-4110-A2CE-9B740D539F7C</a:ObjectID>
<a:Name>StatutDossier</a:Name>
<a:Code>StatutDossier</a:Code>
<a:CreationDate>1795623514</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624765</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o178">
<a:ObjectID>373DB46D-E974-48B2-AEAC-0F8F81489DDC</a:ObjectID>
<a:Name>provisoire</a:Name>
<a:Code>provisoire</a:Code>
<a:CreationDate>1795623832</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624407</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o179">
<a:ObjectID>D595C77F-9CF9-4573-86AF-C8790DB4FDCF</a:ObjectID>
<a:Name>valide</a:Name>
<a:Code>valide</a:Code>
<a:CreationDate>1795623832</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624407</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o71">
<a:ObjectID>67B0FFBD-3223-45F8-9267-6AFE686775AB</a:ObjectID>
<a:Name>CanalNotification</a:Name>
<a:Code>CanalNotification</a:Code>
<a:CreationDate>1795623515</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624780</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o180">
<a:ObjectID>FB418EAB-B6BF-40EC-9D4E-B6713B9E6958</a:ObjectID>
<a:Name>email</a:Name>
<a:Code>email</a:Code>
<a:CreationDate>1795623935</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624431</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o181">
<a:ObjectID>BE0967F7-C24B-4E78-B416-432A18CEBF00</a:ObjectID>
<a:Name>appel</a:Name>
<a:Code>appel</a:Code>
<a:CreationDate>1795623935</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624431</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
<o:Class Id="o73">
<a:ObjectID>3321CDBB-C48D-4867-9EEB-E2AAB9635BDD</a:ObjectID>
<a:Name>StatutNotification</a:Name>
<a:Code>StatutNotification</a:Code>
<a:CreationDate>1795623515</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795625043</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:Stereotype>Enum</a:Stereotype>
<a:UseParentNamespace>0</a:UseParentNamespace>
<c:Attributes>
<o:Attribute Id="o182">
<a:ObjectID>1C963576-2C3A-416E-B6B9-3DF64124E822</a:ObjectID>
<a:Name>enAttente</a:Name>
<a:Code>enAttente</a:Code>
<a:CreationDate>1795624019</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624449</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o183">
<a:ObjectID>B990D70B-6C06-43A8-BEB6-4CE1BF920037</a:ObjectID>
<a:Name>envoyee</a:Name>
<a:Code>envoyee</a:Code>
<a:CreationDate>1795624019</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624449</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o184">
<a:ObjectID>91976810-CC96-452F-AAF5-65D8CE3FD812</a:ObjectID>
<a:Name>echec</a:Name>
<a:Code>echec</a:Code>
<a:CreationDate>1795624019</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624449</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
<o:Attribute Id="o185">
<a:ObjectID>461AE42B-9D07-4707-9F81-0B5B6ABA053F</a:ObjectID>
<a:Name>annulee</a:Name>
<a:Code>annulee</a:Code>
<a:CreationDate>1795624019</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624449</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:DataType>EnumConstant</a:DataType>
<a:Attribute.Visibility>-</a:Attribute.Visibility>
</o:Attribute>
</c:Attributes>
</o:Class>
</c:Classes>
<c:Associations>
<o:Association Id="o12">
<a:ObjectID>CCB53919-4C2F-4E65-8452-9BD3B74CDA12</a:ObjectID>
<a:Name>rattache a</a:Name>
<a:Code>rattacheA</a:Code>
<a:CreationDate>1794334447</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334738</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..*</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o46"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o44"/>
</c:Object2>
</o:Association>
<o:Association Id="o15">
<a:ObjectID>1C8F7891-77DF-44D8-AED1-E7F60A90B1C3</a:ObjectID>
<a:Name>exerce</a:Name>
<a:Code>exerce</a:Code>
<a:CreationDate>1794334449</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334541</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..*</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o45"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o44"/>
</c:Object2>
</o:Association>
<o:Association Id="o19">
<a:ObjectID>B87E411F-3256-41FB-8B98-8EE1A6A63235</a:ObjectID>
<a:Name>possede</a:Name>
<a:Code>possede</a:Code>
<a:CreationDate>1794334802</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335497</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleBIndicator>C</a:RoleBIndicator>
<a:RoleAMultiplicity>1..1</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o47"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o48"/>
</c:Object2>
</o:Association>
<o:Association Id="o22">
<a:ObjectID>71D51686-F63D-4BCF-B563-5A82D8B9D018</a:ObjectID>
<a:Name>concerne</a:Name>
<a:Code>concerne</a:Code>
<a:CreationDate>1794334803</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334900</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>1..1</a:RoleAMultiplicity>
<a:RoleBMultiplicity>0..*</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,224={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,17=java.util.HashSet

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o49"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o48"/>
</c:Object2>
</o:Association>
<o:Association Id="o25">
<a:ObjectID>569AF770-238E-4F42-9797-D4093D36FA40</a:ObjectID>
<a:Name>occupe</a:Name>
<a:Code>occupe</a:Code>
<a:CreationDate>1794334805</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334951</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..*</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o50"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o49"/>
</c:Object2>
</o:Association>
<o:Association Id="o28">
<a:ObjectID>35C612FC-52C8-41A3-8304-81B2AF379154</a:ObjectID>
<a:Name>prevenir</a:Name>
<a:Code>prevenir</a:Code>
<a:CreationDate>1794335025</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624233</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..*</a:RoleAMultiplicity>
<a:RoleBMultiplicity>0..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o49"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o51"/>
</c:Object2>
</o:Association>
<o:Association Id="o31">
<a:ObjectID>54E7E397-A767-4880-9F10-99CB5867921C</a:ObjectID>
<a:Name>donner lieu</a:Name>
<a:Code>donnerLieu</a:Code>
<a:CreationDate>1794335106</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335128</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..1</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o49"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o52"/>
</c:Object2>
</o:Association>
<o:Association Id="o33">
<a:ObjectID>BA2079F4-C465-42C1-8C30-61CF804A4086</a:ObjectID>
<a:Name>programmer suivi</a:Name>
<a:Code>programmerSuivi</a:Code>
<a:CreationDate>1794335242</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335293</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..1</a:RoleAMultiplicity>
<a:RoleBMultiplicity>0..*</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,224={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,17=java.util.HashSet

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o49"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o52"/>
</c:Object2>
</o:Association>
<o:Association Id="o36">
<a:ObjectID>231F5907-5EFB-4F6E-A6C9-3BBCAC42F912</a:ObjectID>
<a:Name>prescrire</a:Name>
<a:Code>prescrire</a:Code>
<a:CreationDate>1794335342</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335436</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAIndicator>C</a:RoleAIndicator>
<a:RoleAMultiplicity>1..1</a:RoleAMultiplicity>
<a:RoleBMultiplicity>0..*</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,224={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,17=java.util.HashSet

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o53"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o52"/>
</c:Object2>
</o:Association>
<o:Association Id="o38">
<a:ObjectID>AA3F698E-7827-4961-A701-AA237805756A</a:ObjectID>
<a:Name>propose</a:Name>
<a:Code>propose</a:Code>
<a:CreationDate>1794335751</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794335809</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..*</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o44"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o50"/>
</c:Object2>
</o:Association>
<o:Association Id="o40">
<a:ObjectID>CFC6726F-6FC6-4491-A3B4-4DB9781102F3</a:ObjectID>
<a:Name>ouvre</a:Name>
<a:Code>ouvre</a:Code>
<a:CreationDate>1795003238</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795016999</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleBName>Agent</a:RoleBName>
<a:RoleAMultiplicity>0..*</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o43"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o48"/>
</c:Object2>
</o:Association>
<o:Association Id="o42">
<a:ObjectID>EF6CBF5E-005D-48BC-A1E8-1018F7CE2BA1</a:ObjectID>
<a:Name>enregistre</a:Name>
<a:Code>enregistre</a:Code>
<a:CreationDate>1795003244</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1795624204</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:RoleAMultiplicity>0..*</a:RoleAMultiplicity>
<a:RoleBMultiplicity>1..1</a:RoleBMultiplicity>
<a:RoleBNavigability>0</a:RoleBNavigability>
<a:ExtendedAttributesText>{0DEDDB90-46E2-45A0-886E-411709DA0DC9},Java,276={72FA5C48-5524-4DF7-8187-ABB19AB5AF9E},roleAContainer,6=&lt;None&gt;
{F6FFC71C-C472-4261-A710-B0BCC0BF4D58},roleAImplementationClass,6=&lt;None&gt;
{C11C9F66-6453-43A2-8824-6654518CF65A},roleBImplementationClass,6=&lt;None&gt;
{78C31404-0EE5-4FD0-9038-EE396B305F05},roleBContainer,6=&lt;None&gt;

</a:ExtendedAttributesText>
<c:Object1>
<o:Class Ref="o43"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o49"/>
</c:Object2>
</o:Association>
</c:Associations>
<c:Generalizations>
<o:Generalization Id="o9">
<a:ObjectID>EE470C79-EAB4-41D1-A824-3405D5D733BD</a:ObjectID>
<a:Name>Generalisation_2</a:Name>
<a:Code>Generalisation_2</a:Code>
<a:CreationDate>1794334009</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334009</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Object1>
<o:Class Ref="o43"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o44"/>
</c:Object2>
</o:Generalization>
</c:Generalizations>
<c:Dependencies>
<o:Dependency Id="o186">
<a:ObjectID>AEF1098E-7B8C-49AE-8F02-DCBCC30A24FB</a:ObjectID>
<a:Name>Dependance_1</a:Name>
<a:Code>Dependance_1</a:Code>
<a:CreationDate>1794334428</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794334428</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<c:Object1>
<o:Class Ref="o46"/>
</c:Object1>
<c:Object2>
<o:Class Ref="o44"/>
</c:Object2>
</o:Dependency>
</c:Dependencies>
<c:TargetModels>
<o:TargetModel Id="o187">
<a:ObjectID>2FC30157-52E8-4896-A37F-BA4644B9FD43</a:ObjectID>
<a:Name>Java</a:Name>
<a:Code>Java</a:Code>
<a:CreationDate>1794325770</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794325770</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:TargetModelURL>file:///%_OBJLANG%/java5-j2ee14.xol</a:TargetModelURL>
<a:TargetModelID>0DEDDB90-46E2-45A0-886E-411709DA0DC9</a:TargetModelID>
<a:TargetModelClassID>1811206C-1A4B-11D1-83D9-444553540000</a:TargetModelClassID>
<c:SessionShortcuts>
<o:Shortcut Ref="o3"/>
</c:SessionShortcuts>
</o:TargetModel>
<o:TargetModel Id="o188">
<a:ObjectID>16886034-D466-477F-ABEE-1D7CDA390B06</a:ObjectID>
<a:Name>WSDL for Java</a:Name>
<a:Code>WSDLJava</a:Code>
<a:CreationDate>1794325771</a:CreationDate>
<a:Creator>hp</a:Creator>
<a:ModificationDate>1794325771</a:ModificationDate>
<a:Modifier>hp</a:Modifier>
<a:TargetModelURL>file:///%_XEM%/WSDLJ2EE.xem</a:TargetModelURL>
<a:TargetModelID>C8F5F7B2-CF9D-4E98-8301-959BB6E86C8A</a:TargetModelID>
<a:TargetModelClassID>186C8AC3-D3DC-11D3-881C-00508B03C75C</a:TargetModelClassID>
<c:SessionShortcuts>
<o:Shortcut Ref="o4"/>
</c:SessionShortcuts>
</o:TargetModel>
</c:TargetModels>
</o:Model>
</c:Children>
</o:RootObject>

</Model>