// v6 controls are descriptive data shared by validation, UI, docs and tests.
export const STUDIO_FIELDS=[
 ['contrastBoost','Higher contrast','switch',false,'Accessibility'],
 ['solidPanels','Solid panels / reduce transparency','switch',false,'Accessibility'],
 ['largeTargets','Larger buttons and touch targets','switch',false,'Accessibility'],
 ['strongFocus','High visibility keyboard focus','switch',true,'Accessibility'],
 ['underlineLinks','Underline links','switch',false,'Accessibility'],
 ['readingWidth','Reading width','select','wide','Typography',['wide','focused']],
 ['lineSpacing','Line height','range',1.5,'Typography',[1.3,2,.1]],
 ['letterSpacing','Letter spacing (em)','range',0,'Typography',[0,.12,.01]],
 ['wordSpacing','Word spacing (em)','range',0,'Typography',[0,.3,.02]],
 ['bodyWeight','Text weight','range',400,'Typography',[350,650,50]],
 ['headingWeight','Heading weight','range',500,'Typography',[400,700,50]],
 ['disableLigatures','Separate letter ligatures','switch',false,'Typography'],
 ['hideDecorations','Hide decorative artwork','switch',false,'Accessibility'],
 ['readingGuide','Pointer reading guide','switch',false,'Accessibility'],
 ['guideSize','Reading guide height','range',48,'Accessibility',[24,96,8]],
 ['clock24','24-hour dashboard clock','switch',false,'Layout'],
 ['hideClock','Hide dashboard clock','switch',false,'Layout'],
 ['hideHeroAccent','Hide greeting accent','switch',false,'Layout'],
 ['quietAnnouncements','Silence optional status announcements','switch',false,'Accessibility'],
 ['stickyToolbar','Keep navigation visible while scrolling','switch',true,'Layout'],
 ['compactNav','Compact navigation labels','switch',false,'Layout'],
 ['focusLayout','Prioritize the focus timer','switch',false,'Layout'],
 ['widgetScale','Page panel text size (%)','range',100,'Page panel',[90,125,5]],
 ['widgetOpacity','Page panel opacity (%)','range',96,'Page panel',[85,100,1]],
 ['widgetShowGoal','Page panel: show daily goal','switch',true,'Page panel'],
 ['widgetShowTasks','Page panel: show tasks','switch',true,'Page panel'],
 ['widgetShowLinks','Page panel: show study links','switch',true,'Page panel'],
 ['widgetHideFullscreen','Hide page button during fullscreen','switch',true,'Page panel'],
 ['motionDuration','Animation duration (%)','range',100,'Motion',[50,150,10]],
 ['motionHover','Hover animations','switch',true,'Motion'],
 ['motionPress','Button press animations','switch',true,'Motion'],
 ['motionEntrance','View entrance animations','switch',true,'Motion'],
 ['pageTransition','Page transition','select','spring','Motion',['spring','fade','none']],
 ['glassFrost','Liquid glass frost (%)','range',60,'Layout',[0,100,5]]
];
export const STUDIO_DEFAULTS=Object.fromEntries(STUDIO_FIELDS.map(([key,,kind,value])=>[key,value]));
export function validateStudio(s){for(const [key,label,kind,,group,bounds]of STUDIO_FIELDS){if(kind==='switch')s[key]=!!s[key];else if(kind==='range'){s[key]=Number(s[key]);if(!Number.isFinite(s[key])||s[key]<bounds[0]||s[key]>bounds[1])throw new Error(label+' is outside its allowed range.');}else if(!bounds.includes(s[key]))throw new Error('Choose a valid '+label.toLowerCase()+'.');}return s;}
export const STUDIO_VIEWS=['dashboard','planner','activity','insights','growth','settings'];
export function safeDraft(values){const out={};for(const [key,value]of Object.entries(values||{})){if(/key|credential|token|secret|password/i.test(key))continue;if(key in STUDIO_DEFAULTS||/^[a-zA-Z][a-zA-Z0-9]{0,49}$/.test(key)){if(typeof value==='boolean'||typeof value==='number')out[key]=value;else if(typeof value==='string')out[key]=value.slice(0,60000);}}return out;}
