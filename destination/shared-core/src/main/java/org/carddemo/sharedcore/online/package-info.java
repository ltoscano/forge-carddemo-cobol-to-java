/**
 * What every translated online program of CardDemo needs besides the contracts of {@code program}, written once for the
 * 25 online programs (issue #72; the pieces the translation of COSGN00C found missing, issue #16):
 *
 * <ul>
 *   <li>{@link org.carddemo.sharedcore.online.Commarea}, {@link org.carddemo.sharedcore.online.CardDemoCommarea}: the
 *       commarea by field, COCOM01Y and a program's own fields after it.</li>
 *   <li>{@link org.carddemo.sharedcore.online.SymbolicMap}, {@link org.carddemo.sharedcore.online.SymbolicMaps}: the
 *       symbolic maps of the 21 maps, generated from the inventory, never written by hand; RECEIVE and SEND MAP.</li>
 *   <li>{@link org.carddemo.sharedcore.online.Cics}, {@link org.carddemo.sharedcore.online.Dfhresp}: EIBRESP numbers,
 *       forced answers of a test, the region identity (ASSIGN APPLID, SYSID).</li>
 *   <li>{@link org.carddemo.sharedcore.online.Dfhbmsca}, {@link org.carddemo.sharedcore.online.CcdaScreenTitle},
 *       {@link org.carddemo.sharedcore.online.CcdaCommonMessages}, {@link org.carddemo.sharedcore.online.WsDateTime}: the
 *       copybooks DFHBMSCA, COTTL01Y, CSMSG01Y and CSDAT01Y, copied by all 21 programs with a map. DFHAID is
 *       {@link org.carddemo.sharedcore.program.Aid}.</li>
 *   <li>{@link org.carddemo.sharedcore.online.CcWorkArea}, {@link org.carddemo.sharedcore.online.AbendData},
 *       {@link org.carddemo.sharedcore.online.AbendRoutine}: the copybooks CVCRD01Y with CSSTRPFY (seven programs) and
 *       CSMSG02Y with the paragraph ABEND-ROUTINE (seven copy it, five use it), written by the pathfinder COCRDSLC and
 *       moved here (issue #85). The template CSSETATY is {@link org.carddemo.sharedcore.online.SymbolicMap#csSetAty}.</li>
 *   <li>{@link org.carddemo.sharedcore.online.CicsTime}: EXEC CICS ASKTIME and FORMATTIME (four programs), and
 *       {@link org.carddemo.sharedcore.online.Display}: DISPLAY in an online task (eleven programs), written by the
 *       pathfinder CODATE01 and moved here (issue #108). Its MQ side is package {@code org.carddemo.sharedcore.mq}.</li>
 * </ul>
 *
 * Unlike the rest of the shared core this package knows records of the application: the copybooks every online
 * program copies, which no single context owns.
 */
package org.carddemo.sharedcore.online;
