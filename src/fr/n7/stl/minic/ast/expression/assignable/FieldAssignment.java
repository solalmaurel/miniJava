/**
 * 
 */
package fr.n7.stl.minic.ast.expression.assignable;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.expression.AbstractField;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.instruction.declaration.VariableDeclaration;
import fr.n7.stl.minic.ast.expression.accessible.VariableAccess;
import fr.n7.stl.minic.ast.expression.accessible.IdentifierAccess;
import fr.n7.stl.minic.ast.expression.accessible.FieldAccess;
import fr.n7.stl.minic.ast.expression.assignable.VariableAssignment;

/**
 * Abstract Syntax Tree node for an expression whose computation assigns a field in a record.
 * @author Marc Pantel
 *
 */
public class FieldAssignment extends AbstractField<AssignableExpression> implements AssignableExpression {

	/**
	 * Construction for the implementation of a record field assignment expression Abstract Syntax Tree node.
	 * @param _record Abstract Syntax Tree for the record part in a record field assignment expression.
	 * @param _name Name of the field in the record field assignment expression.
	 */
	public FieldAssignment(AssignableExpression _record, String _name) {
		super(_record, _name);
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.impl.FieldAccessImpl#getCode(fr.n7.stl.tam.ast.TAMFactory)
	 */
	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment frag = _factory.createFragment();
		Expression exp = this.record;
		int off = this.field.getOffset();
		
		// Remonter la chaîne des accès aux champs jusqu'à la variable de base
		while (exp instanceof FieldAccess) {
			exp = ((FieldAccess) exp).getRecord();
		}
		
		// Récupérer la déclaration de variable selon le type de l'expression
		VariableDeclaration vd;
		if (exp instanceof IdentifierAccess) {
			VariableAccess va = (VariableAccess) ((IdentifierAccess) exp).getExpression();
			vd = (VariableDeclaration) va.getDeclaration();
		} else if (exp instanceof VariableAssignment) {
			vd = ((VariableAssignment) exp).getDeclaration();
		} else {
			throw new SemanticsUndefinedException("Unexpected expression type in FieldAssignment");
		}
		
		// Générer le code pour stocker la valeur
		frag.add(_factory.createStore(vd.getRegister(), vd.getOffset()+off, this.field.getType().length()));
		return frag;
	}
	
}
